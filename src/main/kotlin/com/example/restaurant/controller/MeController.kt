package com.example.restaurant.controller

import com.example.restaurant.dto.MeResponse
import com.example.restaurant.security.AUTH_USER_ATTRIBUTE
import com.example.restaurant.security.AuthUser
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestAttribute
import org.springframework.web.bind.annotation.RestController

@RestController
class MeController {

    @GetMapping("/me")
    fun me(@RequestAttribute(name = AUTH_USER_ATTRIBUTE) authUser: AuthUser): MeResponse =
        MeResponse(subject = authUser.subject, role = authUser.role)
}
