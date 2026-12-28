package com.gpushop.common;

import java.util.List;

/** Một trang kết quả; page bắt đầu từ 1. */
public record Page<T>(List<T> items, int page, int size, long total) {
}
