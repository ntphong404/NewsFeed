"""Tổng hợp kết quả Macrobenchmark thành bảng cho Chương 5.

Cách dùng:
    python summarize.py results\\20261207_2219_90hz_partial
    python summarize.py results\\..._90hz_partial results\\..._60hz_partial   (gộp nhiều thư mục)

Đơn vị thống kê là LẦN LẶP, không phải khung hình: các khung trong cùng một lần lặp
phụ thuộc nhau, gộp chúng lại rồi kiểm định sẽ cho p-value nhỏ một cách giả tạo.
Mỗi lần lặp được rút gọn thành một con số (ví dụ P95 của frameDurationCpuMs trong lần đó),
rồi so sánh 10 con số của cấu hình này với 10 con số của cấu hình đối chứng.

Chỉ số chính:
    S1 (khởi động)      : timeToInitialDisplayMs
    S2–S5 (khung hình)  : P95 của frameDurationCpuMs trong mỗi lần lặp
Chỉ số phụ (mô tả)      : P99 frameDurationCpuMs, P95/P99 frameOverrunMs, jank % (overrun > 0)

Đối chứng:
    B0, T1…T7, ALL  so với B0      (tác dụng khi bật riêng từng kỹ thuật)
    ALL-Tx          so với ALL     (ablation: bỏ một kỹ thuật thì mất bao nhiêu)
Khi gộp nhiều thư mục, đối chứng lấy trong cùng thư mục (cùng tần số quét).

Kiểm định: Mann–Whitney U hai phía trên giá trị từng lần lặp, hiệu chỉnh Holm trong mỗi kịch bản.
Cỡ hiệu ứng: Cliff's delta (âm = nhỏ hơn đối chứng = tốt hơn với chỉ số thời gian).
Khoảng tin cậy: bootstrap 95% (10 000 lần, hạt giống cố định) cho chênh lệch trung vị.

Đầu ra: summary.csv và summary.md trong thư mục đầu tiên. Chỉ dùng thư viện chuẩn.
"""
import csv
import json
import math
import random
import sys
import zlib
from pathlib import Path

ORDER = ["B0", "T1", "T1A", "T1B", "T2", "T3", "T4", "T5", "T6", "T7", "ALL",
         "ALL-T1", "ALL-T2", "ALL-T3", "ALL-T4", "ALL-T5", "ALL-T6", "ALL-T7", "B0_end"]
BOOT = 10_000
ALPHA = 0.05


# ---------- thống kê cơ bản ----------

def pct(values, p):
    if not values:
        return float("nan")
    s = sorted(values)
    k = (len(s) - 1) * p / 100
    lo, hi = math.floor(k), math.ceil(k)
    return s[lo] if lo == hi else s[lo] + (s[hi] - s[lo]) * (k - lo)


def median(v):
    return pct(v, 50)


def mann_whitney(a, b):
    """U hai phía. Mẫu nhỏ, không trùng hạng: phân phối chính xác; còn lại: xấp xỉ chuẩn."""
    n1, n2 = len(a), len(b)
    if n1 < 2 or n2 < 2:
        return float("nan")
    allv = sorted([(v, 0) for v in a] + [(v, 1) for v in b])
    ranks, ties, i = [0.0] * len(allv), 0.0, 0
    while i < len(allv):
        j = i
        while j + 1 < len(allv) and allv[j + 1][0] == allv[i][0]:
            j += 1
        for k in range(i, j + 1):
            ranks[k] = (i + j) / 2 + 1
        ties += (j - i + 1) ** 3 - (j - i + 1)
        i = j + 1
    r1 = sum(r for r, (_, g) in zip(ranks, allv) if g == 0)
    u = r1 - n1 * (n1 + 1) / 2
    if ties == 0 and n1 + n2 <= 40:
        # Đếm số cách sắp hạng cho ra U <= u (quy hoạch động), p hai phía.
        cnt = _u_counts(n1, n2)
        total = sum(cnt)
        lo = min(u, n1 * n2 - u)
        p = 2 * sum(cnt[: int(lo) + 1]) / total
        return min(1.0, p)
    n = n1 + n2
    sigma = math.sqrt(n1 * n2 / 12 * ((n + 1) - ties / (n * (n - 1))))
    if sigma == 0:
        return 1.0
    z = (abs(u - n1 * n2 / 2) - 0.5) / sigma
    return math.erfc(max(z, 0) / math.sqrt(2))


_U_CACHE = {}


def _u_counts(n1, n2):
    key = (n1, n2)
    if key not in _U_CACHE:
        # f[i][j] = đa thức đếm số dãy có i phần tử nhóm 1, j phần tử nhóm 2 theo U
        f = [[None] * (n2 + 1) for _ in range(n1 + 1)]
        for i in range(n1 + 1):
            for j in range(n2 + 1):
                if i == 0 or j == 0:
                    f[i][j] = [1]
                    continue
                # Phần tử lớn nhất thuộc nhóm 1: nó lớn hơn cả j phần tử nhóm 2, U tăng j.
                a = [0] * j + f[i - 1][j]
                # Phần tử lớn nhất thuộc nhóm 2: U không đổi.
                b = f[i][j - 1]
                size = max(len(a), len(b))
                f[i][j] = [(a[k] if k < len(a) else 0) + (b[k] if k < len(b) else 0) for k in range(size)]
        _U_CACHE[key] = f[n1][n2]
    return _U_CACHE[key]


def cliffs_delta(a, b):
    if not a or not b:
        return float("nan")
    gt = sum(1 for x in a for y in b if x > y)
    lt = sum(1 for x in a for y in b if x < y)
    return (gt - lt) / (len(a) * len(b))


def cliff_label(d):
    d = abs(d)
    if math.isnan(d):
        return ""
    return "không đáng kể" if d < 0.147 else "nhỏ" if d < 0.33 else "vừa" if d < 0.474 else "lớn"


def boot_ci_diff(a, b, seed):
    """Khoảng tin cậy 95% của median(a) - median(b) bằng bootstrap phân vị."""
    if len(a) < 2 or len(b) < 2:
        return float("nan"), float("nan")
    rnd = random.Random(seed)
    diffs = []
    for _ in range(BOOT):
        ra = [a[rnd.randrange(len(a))] for _ in a]
        rb = [b[rnd.randrange(len(b))] for _ in b]
        diffs.append(median(ra) - median(rb))
    return pct(diffs, 2.5), pct(diffs, 97.5)


def holm(pvals):
    """Trả về p đã hiệu chỉnh Holm, giữ nguyên thứ tự."""
    idx = [i for i, p in enumerate(pvals) if not math.isnan(p)]
    order = sorted(idx, key=lambda i: pvals[i])
    m = len(order)
    adj = [float("nan")] * len(pvals)
    running = 0.0
    for rank, i in enumerate(order):
        running = max(running, min(1.0, (m - rank) * pvals[i]))
        adj[i] = running
    return adj


# ---------- đọc dữ liệu ----------

def per_iteration(sampled, name, fn):
    runs = sampled.get(name, {}).get("runs", [])
    return [fn(r) for r in runs if isinstance(r, list) and r]


def load(dirs):
    data = {}  # (cfg, group, test) -> dict
    for d in dirs:
        d = Path(d)
        group = d.name if len(dirs) > 1 else ""
        for f in sorted(d.glob("*.json")):
            js = json.loads(f.read_text(encoding="utf-8"))
            for b in js.get("benchmarks", []):
                s = b.get("sampledMetrics", {})
                row = {
                    "trace": {k: m.get("runs", []) for k, m in b.get("metrics", {}).items()},
                    "cpu_p50": per_iteration(s, "frameDurationCpuMs", lambda r: pct(r, 50)),
                    "cpu_p95": per_iteration(s, "frameDurationCpuMs", lambda r: pct(r, 95)),
                    "cpu_p99": per_iteration(s, "frameDurationCpuMs", lambda r: pct(r, 99)),
                    "ovr_p95": per_iteration(s, "frameOverrunMs", lambda r: pct(r, 95)),
                    "ovr_p99": per_iteration(s, "frameOverrunMs", lambda r: pct(r, 99)),
                    "jank": per_iteration(s, "frameOverrunMs",
                                          lambda r: 100 * sum(1 for v in r if v > 0) / len(r)),
                }
                data[(f.stem, group, b["name"])] = row
    return data


def primary(row, test):
    if test.startswith("s1"):
        return "timeToInitialDisplayMs", row["trace"].get("timeToInitialDisplayMs", [])
    return "P95 CPU/khung (ms)", row["cpu_p95"]


def reference_of(cfg):
    if cfg == "B0":
        return None
    return "ALL" if cfg.startswith("ALL-") else "B0"


def sort_key(key):
    cfg, group = key
    return (group, ORDER.index(cfg) if cfg in ORDER else len(ORDER), cfg)


def fmt(v, nd=1):
    if v is None or (isinstance(v, float) and math.isnan(v)):
        return "–"
    return f"{v:.{nd}f}"


def fmt_p(p):
    if p is None or math.isnan(p):
        return "–"
    return "<0.001" if p < 0.001 else f"{p:.3f}"


# ---------- chương trình chính ----------

def main():
    if len(sys.argv) < 2:
        print(__doc__)
        sys.exit(1)
    dirs = sys.argv[1:]
    data = load(dirs)
    if not data:
        print("Không có file JSON nào.")
        sys.exit(1)
    sys.stdout.reconfigure(encoding="utf-8")

    tests = sorted({t for _, _, t in data})
    rows, md = [], []
    for test in tests:
        keys = sorted({(c, g) for c, g, t in data if t == test}, key=sort_key)
        trace_names = sorted({m for (c, g, t), r in data.items() if t == test for m in r["trace"]
                              if m not in ("frameCount", "timeToInitialDisplayMs", "timeToFullDisplayMs")})
        recs = []
        for cfg, group in keys:
            row = data[(cfg, group, test)]
            pname, pvals = primary(row, test)
            ref = reference_of(cfg)
            rrow = data.get((ref, group, test)) if ref else None
            rec = {"test": test, "group": group, "config": cfg, "n": len(pvals),
                   "metric": pname, "median": median(pvals), "ref": ref or ""}
            if rrow is not None:
                _, rvals = primary(rrow, test)
                rec["diff"] = median(pvals) - median(rvals)
                rec["ci_lo"], rec["ci_hi"] = boot_ci_diff(pvals, rvals, seed=zlib.crc32(f"{cfg}|{group}|{test}".encode()))
                rec["p_raw"] = mann_whitney(pvals, rvals)
                rec["cliff"] = cliffs_delta(pvals, rvals)
            if not test.startswith("s1"):
                rec["cpu_p99"] = median(row["cpu_p99"])
                rec["ovr_p95"] = median(row["ovr_p95"])
                rec["ovr_p99"] = median(row["ovr_p99"])
                rec["jank_pct"] = median(row["jank"])
            for m in trace_names:
                rec[m] = median(row["trace"].get(m, [])) if row["trace"].get(m) else float("nan")
            recs.append(rec)

        adj = holm([r.get("p_raw", float("nan")) for r in recs])
        for r, a in zip(recs, adj):
            r["p_holm"] = a
        rows += recs

        pname = recs[0]["metric"]
        md.append(f"\n### {test}  (chỉ số chính: {pname}, trung vị qua các lần lặp)\n")
        head = ["Cấu hình", "n", pname, "So với", "Δ trung vị [KTC 95%]", "p (Holm)", "Cliff δ"]
        if not test.startswith("s1"):
            head += ["P99 CPU", "P95 overrun", "P99 overrun", "Jank %"]
        head += trace_names
        md.append("| " + " | ".join(head) + " |")
        md.append("|" + "---|" * len(head))
        for r in recs:
            name = r["config"] + (f" @{r['group']}" if r["group"] else "")
            if "diff" in r:
                delta = f"{r['diff']:+.2f} [{r['ci_lo']:+.2f}; {r['ci_hi']:+.2f}]"
                sig = fmt_p(r["p_holm"]) + (" *" if r["p_holm"] < ALPHA else "")
                cl = f"{r['cliff']:+.2f} ({cliff_label(r['cliff'])})"
            else:
                delta, sig, cl = "–", "–", "–"
            cells = [name, str(r["n"]), fmt(r["median"], 2), r["ref"] or "–", delta, sig, cl]
            if not test.startswith("s1"):
                cells += [fmt(r["cpu_p99"], 2), fmt(r["ovr_p95"], 2), fmt(r["ovr_p99"], 2), fmt(r["jank_pct"])]
            cells += [fmt(r[m], 1) for m in trace_names]
            md.append("| " + " | ".join(cells) + " |")

    md.append("\n* p (Holm) < 0,05. Δ âm và Cliff δ âm = nhỏ hơn đối chứng (tốt hơn với chỉ số thời gian).")
    md.append("Overrun âm = khung xong trước hạn chót. Cliff δ: |δ|<0,147 không đáng kể, <0,33 nhỏ, <0,474 vừa, còn lại lớn.")

    out_dir = Path(dirs[0])
    keys = list(dict.fromkeys(k for r in rows for k in r))
    with open(out_dir / "summary.csv", "w", newline="", encoding="utf-8-sig") as fh:
        w = csv.DictWriter(fh, fieldnames=keys)
        w.writeheader()
        w.writerows(rows)
    (out_dir / "summary.md").write_text("\n".join(md), encoding="utf-8")
    print("\n".join(md))
    print(f"\nĐã ghi {out_dir / 'summary.csv'} và {out_dir / 'summary.md'}")


if __name__ == "__main__":
    main()
