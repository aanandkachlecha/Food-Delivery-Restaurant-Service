package com.example.restaurant.exception

class BusinessException(
    val kind: ErrorKind,
    val title: String,
    val detail: String
) : RuntimeException(detail)
