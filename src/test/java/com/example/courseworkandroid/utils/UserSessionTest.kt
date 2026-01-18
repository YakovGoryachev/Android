package com.example.courseworkandroid.utils

import android.content.Context
import android.content.SharedPreferences
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class UserSessionTest {

    @Mock
    private lateinit var mockContext: Context

    @Mock
    private lateinit var mockSharedPreferences: SharedPreferences

    @Mock
    private lateinit var mockEditor: SharedPreferences.Editor

    @Before
    fun setUp() {
        println("========================================")
        println("Настройка тестов UserSession")
        println("========================================")
        
        // Настройка моков для тестов с моками
        `when`(mockContext.getSharedPreferences("user_session", Context.MODE_PRIVATE))
            .thenReturn(mockSharedPreferences)
        `when`(mockSharedPreferences.edit()).thenReturn(mockEditor)
        `when`(mockEditor.putInt(anyString(), anyInt())).thenReturn(mockEditor)
        `when`(mockEditor.putString(anyString(), anyString())).thenReturn(mockEditor)
        `when`(mockEditor.clear()).thenReturn(mockEditor)
    }

    @Test
    fun `saveUser сохраняет userId и email`() {
        println("\n[TEST] saveUser сохраняет userId и email")
        // Given
        val userId = 123
        val email = "test@example.com"
        println("  Подготовка: userId=$userId, email=$email")

        // When
        UserSession.saveUser(mockContext, userId, email)
        println("  Выполнение: сохранение пользователя")

        // Then
        verify(mockEditor).putInt("user_id", userId)
        verify(mockEditor).putString("user_email", email)
        verify(mockEditor).apply()
        println("  ✓ Тест пройден успешно: данные сохранены корректно")
    }

    @Test
    fun `getCurrentUserId возвращает null когда пользователь не сохранен`() {
        println("\n[TEST] getCurrentUserId возвращает null когда пользователь не сохранен")
        // Given
        `when`(mockSharedPreferences.getInt("user_id", -1)).thenReturn(-1)
        println("  Подготовка: пользователь не сохранен (userId = -1)")

        // When
        val result = UserSession.getCurrentUserId(mockContext)
        println("  Выполнение: получение userId")

        // Then
        assertNull(result)
        println("  ✓ Тест пройден успешно: вернулся null как ожидалось")
    }

    @Test
    fun `getCurrentUserId возвращает userId когда пользователь сохранен`() {
        println("\n[TEST] getCurrentUserId возвращает userId когда пользователь сохранен")
        // Given
        val userId = 456
        `when`(mockSharedPreferences.getInt("user_id", -1)).thenReturn(userId)
        println("  Подготовка: пользователь сохранен с userId=$userId")

        // When
        val result = UserSession.getCurrentUserId(mockContext)
        println("  Выполнение: получение userId, результат=$result")

        // Then
        assertEquals(userId, result)
        println("  ✓ Тест пройден успешно: вернулся корректный userId")
    }

    @Test
    fun `getCurrentUserEmail возвращает null когда email не сохранен`() {
        println("\n[TEST] getCurrentUserEmail возвращает null когда email не сохранен")
        // Given
        `when`(mockSharedPreferences.getString("user_email", null)).thenReturn(null)
        println("  Подготовка: email не сохранен")

        // When
        val result = UserSession.getCurrentUserEmail(mockContext)
        println("  Выполнение: получение email")

        // Then
        assertNull(result)
        println("  ✓ Тест пройден успешно: вернулся null как ожидалось")
    }

    @Test
    fun `getCurrentUserEmail возвращает email когда пользователь сохранен`() {
        println("\n[TEST] getCurrentUserEmail возвращает email когда пользователь сохранен")
        // Given
        val email = "user@test.com"
        `when`(mockSharedPreferences.getString("user_email", null)).thenReturn(email)
        println("  Подготовка: email сохранен: $email")

        // When
        val result = UserSession.getCurrentUserEmail(mockContext)
        println("  Выполнение: получение email, результат=$result")

        // Then
        assertEquals(email, result)
        println("  ✓ Тест пройден успешно: вернулся корректный email")
    }

    @Test
    fun `clearUser очищает все данные`() {
        println("\n[TEST] clearUser очищает все данные")
        // When
        UserSession.clearUser(mockContext)
        println("  Выполнение: очистка данных пользователя")

        // Then
        verify(mockEditor).clear()
        verify(mockEditor).apply()
        println("  ✓ Тест пройден успешно: данные очищены")
    }

    @Test
    fun `isLoggedIn возвращает false когда пользователь не залогинен`() {
        println("\n[TEST] isLoggedIn возвращает false когда пользователь не залогинен")
        // Given
        `when`(mockSharedPreferences.getInt("user_id", -1)).thenReturn(-1)
        println("  Подготовка: пользователь не залогинен")

        // When
        val result = UserSession.isLoggedIn(mockContext)
        println("  Выполнение: проверка статуса входа, результат=$result")

        // Then
        assertFalse(result)
        println("  ✓ Тест пройден успешно: вернулся false как ожидалось")
    }

    @Test
    fun `isLoggedIn возвращает true когда пользователь залогинен`() {
        println("\n[TEST] isLoggedIn возвращает true когда пользователь залогинен")
        // Given
        val userId = 789
        `when`(mockSharedPreferences.getInt("user_id", -1)).thenReturn(userId)
        println("  Подготовка: пользователь залогинен с userId=$userId")

        // When
        val result = UserSession.isLoggedIn(mockContext)
        println("  Выполнение: проверка статуса входа, результат=$result")

        // Then
        assertTrue(result)
        println("  ✓ Тест пройден успешно: вернулся true как ожидалось")
    }
}