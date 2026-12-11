
### s2_flingFeed  (chỉ số chính: P95 CPU/khung (ms), trung vị qua các lần lặp)

| Cấu hình | n | P95 CPU/khung (ms) | So với | Δ trung vị [KTC 95%] | p (Holm) | Cliff δ | P99 CPU | P95 overrun | P99 overrun | Jank % | NF_DecodeFullSizeCount | NF_DecodeFullSizeSumMs | NF_FilterSortCount | NF_RC_PostCardCount |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| B0 | 10 | 38.76 | – | – | – | – | 146.34 | 69.94 | 204.29 | 58.1 | 44.5 | 3044.5 | 57.0 | 783.5 |
| ALL | 10 | 25.01 | B0 | -13.76 [-16.52; -12.28] | <0.001 * | -1.00 (lớn) | 31.95 | 14.84 | 20.53 | 24.1 | 0.0 | 0.0 | 0.0 | 56.0 |

### s4_typeSearch  (chỉ số chính: P95 CPU/khung (ms), trung vị qua các lần lặp)

| Cấu hình | n | P95 CPU/khung (ms) | So với | Δ trung vị [KTC 95%] | p (Holm) | Cliff δ | P99 CPU | P95 overrun | P99 overrun | Jank % | NF_FilterSortCount | NF_FilterSortSumMs |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| B0 | 10 | 50.30 | – | – | – | – | 116.27 | 111.20 | 127.94 | 93.7 | 10.0 | 26.9 |
| ALL | 10 | 12.09 | B0 | -38.20 [-61.21; -22.67] | <0.001 * | -1.00 (lớn) | 12.72 | -1.73 | -0.94 | 3.1 | 0.0 | 0.0 |

* p (Holm) < 0,05. Δ âm và Cliff δ âm = nhỏ hơn đối chứng (tốt hơn với chỉ số thời gian).
Overrun âm = khung xong trước hạn chót. Cliff δ: |δ|<0,147 không đáng kể, <0,33 nhỏ, <0,474 vừa, còn lại lớn.