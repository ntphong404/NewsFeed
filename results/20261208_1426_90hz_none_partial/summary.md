
### s1_coldStartup  (chỉ số chính: timeToInitialDisplayMs, trung vị qua các lần lặp)

| Cấu hình | n | timeToInitialDisplayMs | So với | Δ trung vị [KTC 95%] | p (Holm) | Cliff δ | NF_ParseJsonCount | NF_ParseJsonSumMs |
|---|---|---|---|---|---|---|---|---|
| B0 | 10 | 494.50 | – | – | – | – | 1.0 | 4.9 |
| ALL | 10 | 522.66 | B0 | +28.16 [+15.02; +46.33] | 0.001 * | +0.82 (lớn) | 1.0 | 5.5 |

### s2_flingFeed  (chỉ số chính: P95 CPU/khung (ms), trung vị qua các lần lặp)

| Cấu hình | n | P95 CPU/khung (ms) | So với | Δ trung vị [KTC 95%] | p (Holm) | Cliff δ | P99 CPU | P95 overrun | P99 overrun | Jank % | NF_DecodeFullSizeCount | NF_DecodeFullSizeSumMs | NF_FilterSortCount | NF_RC_PostCardCount |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| B0 | 10 | 8.50 | – | – | – | – | 14.29 | 10.34 | 38.99 | 6.8 | 56.5 | 2230.2 | 78.0 | 1785.5 |
| ALL | 10 | 7.11 | B0 | -1.39 [-1.89; -0.99] | <0.001 * | -1.00 (lớn) | 10.72 | -3.98 | -3.06 | 0.3 | 0.0 | 0.0 | 0.0 | 79.0 |

### s3_slowScrollHeader  (chỉ số chính: P95 CPU/khung (ms), trung vị qua các lần lặp)

| Cấu hình | n | P95 CPU/khung (ms) | So với | Δ trung vị [KTC 95%] | p (Holm) | Cliff δ | P99 CPU | P95 overrun | P99 overrun | Jank % | NF_FilterSortCount | NF_FilterSortSumMs | NF_RC_PostCardCount |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| B0 | 10 | 7.48 | – | – | – | – | 10.21 | -3.97 | 0.37 | 1.1 | 200.0 | 36.9 | 211.5 |
| ALL | 10 | 6.32 | B0 | -1.15 [-1.62; -0.47] | 0.007 * | -0.70 (lớn) | 8.95 | -8.22 | -4.13 | 0.3 | 0.0 | 0.0 | 8.0 |

### s4_typeSearch  (chỉ số chính: P95 CPU/khung (ms), trung vị qua các lần lặp)

| Cấu hình | n | P95 CPU/khung (ms) | So với | Δ trung vị [KTC 95%] | p (Holm) | Cliff δ | P99 CPU | P95 overrun | P99 overrun | Jank % | NF_FilterSortCount | NF_FilterSortSumMs |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| B0 | 10 | 24.92 | – | – | – | – | 60.40 | 50.20 | 58.25 | 16.7 | 10.0 | 19.7 |
| ALL | 10 | 13.62 | B0 | -11.31 [-17.24; -3.06] | 0.003 * | -0.76 (lớn) | 16.59 | 1.40 | 4.28 | 12.5 | 0.0 | 0.0 |

### s5_tapLikes  (chỉ số chính: P95 CPU/khung (ms), trung vị qua các lần lặp)

| Cấu hình | n | P95 CPU/khung (ms) | So với | Δ trung vị [KTC 95%] | p (Holm) | Cliff δ | P99 CPU | P95 overrun | P99 overrun | Jank % | NF_RC_PostCardCount |
|---|---|---|---|---|---|---|---|---|---|---|---|
| B0 | 10 | 9.47 | – | – | – | – | 14.05 | -0.78 | 1.84 | 3.4 | 30.0 |
| ALL | 10 | 8.60 | B0 | -0.87 [-1.98; +1.61] | 0.684 | -0.12 (không đáng kể) | 13.81 | -0.52 | 1.44 | 3.9 | 10.0 |

* p (Holm) < 0,05. Δ âm và Cliff δ âm = nhỏ hơn đối chứng (tốt hơn với chỉ số thời gian).
Overrun âm = khung xong trước hạn chót. Cliff δ: |δ|<0,147 không đáng kể, <0,33 nhỏ, <0,474 vừa, còn lại lớn.