package com.example.restaurant.domain

class DomainRuleException(val title: String, message: String) : RuntimeException(message)
