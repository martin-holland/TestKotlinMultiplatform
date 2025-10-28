package com.example.testkotlinmultiplatform

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ComposeAppCommonTest {

    @Test
    fun testGreetingContainsPlatformName() {
        val greeting = Greeting()
        val result = greeting.greet()
        
        assertNotNull(result, "Greeting should not be null")
        assertTrue(result.startsWith("Hello, "), "Greeting should start with 'Hello, '")
        assertTrue(result.isNotEmpty(), "Greeting should not be empty")
    }

    @Test
    fun testPlatformNameIsNotEmpty() {
        val platform = getPlatform()
        assertTrue(platform.name.isNotEmpty(), "Platform name should not be empty")
    }
}