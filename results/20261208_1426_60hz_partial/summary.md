
### s1_coldStartup  (chỉ số chính: timeToInitialDisplayMs, trung vị qua các lần lặp)

| Cấu hình | n | timeToInitialDisplayMs | So với | Δ trung vị [KTC 95%] | p (Holm) | Cliff δ | NF_ParseJsonCount | NF_ParseJsonSumMs |
|---|---|---|---|---|---|---|---|---|
| B0 | 10 | 474.06 | – | – | – | – | 1.0 | 4.3 |
| ALL | 10 | 460.74 | B0 | -13.33 [-28.13; +4.33] | 0.143 | -0.40 (vừa) | 1.0 | 4.9 |

### s2_flingFeed  (chỉ số chính: P95 CPU/khung (ms), trung vị qua các lần lặp)

| Cấu hình | n | P95 CPU/khung (ms) | So với | Δ trung vị [KTC 95%] | p (Holm) | Cliff δ | P99 CPU | P95 overrun | P99 overrun | Jank % | NF_DecodeFullSizeCount | NF_DecodeFullSizeSumMs | NF_FilterSortCount | NF_RC_PostCardCount |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| B0 | 10 | 10.06 | – | – | – | – | 13.78 | 13.37 | 31.35 | 9.3 | 63.0 | 2270.3 | 89.0 | 1378.0 |
| ALL | 10 | 9.87 | B0 | -0.18 [-0.78; +0.54] | 0.684 | -0.12 (không đáng kể) | 12.43 | -4.59 | -1.57 | 0.6 | 0.0 | 0.0 | 0.0 | 88.5 |

### s3_slowScrollHeader  (chỉ số chính: P95 CPU/khung (ms), trung vị qua các lần lặp)

| Cấu hình | n | P95 CPU/khung (ms) | So với | Δ trung vị [KTC 95%] | p (Holm) | Cliff δ | P99 CPU | P95 overrun | P99 overrun | Jank % | NF_FilterSortCount | NF_FilterSortSumMs | NF_RC_PostCardCount |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| B0 | 10 | 8.15 | – | – | – | – | 10.75 | -5.94 | 2.73 | 1.3 | 128.5 | 24.7 | 144.0 |
| ALL | 10 | 7.32 | B0 | -0.83 [-1.54; +0.68] | 0.218 | -0.34 (vừa) | 9.82 | -7.47 | -4.63 | 0.3 | 0.0 | 0.0 | 8.0 |

### s4_typeSearch  (chỉ số chính: P95 CPU/khung (ms), trung vị qua các lần lặp)

| Cấu hình | n | P95 CPU/khung (ms) | So với | Δ trung vị [KTC 95%] | p (Holm) | Cliff δ | P99 CPU | P95 overrun | P99 overrun | Jank % | NF_FilterSortCount | NF_FilterSortSumMs |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| B0 | 10 | 36.95 | – | – | – | – | 65.47 | 50.71 | 60.54 | 18.8 | 9.0 | 23.0 |
| ALL | 10 | 8.17 | B0 | -28.77 [-33.96; -21.16] | <0.001 * | -1.00 (lớn) | 8.65 | -5.74 | -4.65 | 0.0 | 0.0 | 0.0 |

### s5_tapLikes  (chỉ số chính: P95 CPU/khung (ms), trung vị qua các lần lặp)

| Cấu hình | n | P95 CPU/khung (ms) | So với | Δ trung vị [KTC 95%] | p (Holm) | Cliff δ | P99 CPU | P95 overrun | P99 overrun | Jank % | NF_RC_PostCardCount |
|---|---|---|---|---|---|---|---|---|---|---|---|
| B0 | 10 | 8.20 | – | – | – | – | 11.37 | 5.31 | 6.20 | 7.5 | 30.0 |
| ALL | 10 | 8.66 | B0 | +0.46 [-0.96; +1.96] | 0.481 | +0.20 (nhỏ) | 12.44 | 5.93 | 7.05 | 8.7 | 10.0 |

* p (Holm) < 0,05. Δ âm và Cliff δ âm = nhỏ hơn đối chứng (tốt hơn với chỉ số thời gian).
Overrun âm = khung xong trước hạn chót. Cliff δ: |δ|<0,147 không đáng kể, <0,33 nhỏ, <0,474 vừa, còn lại lớn.