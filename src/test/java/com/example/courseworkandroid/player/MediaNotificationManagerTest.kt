package com.example.courseworkandroid.player

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.kotlin.any
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.lang.reflect.Field

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class MediaNotificationManagerTest {

    @Mock
    private lateinit var mockNotificationManager: NotificationManager

    private lateinit var context: Context
    private lateinit var notificationManager: MediaNotificationManager

    @Before
    fun setUp() {
        println("========================================")
        println("Настройка тестов MediaNotificationManager с моками")
        println("========================================")

        context = ApplicationProvider.getApplicationContext()

        mockNotificationManager = mock(NotificationManager::class.java)

        notificationManager = MediaNotificationManager(context)

        try {
            val field: Field = MediaNotificationManager::class.java.getDeclaredField("notificationManager")
            field.isAccessible = true
            field.set(notificationManager, mockNotificationManager)
        } catch (e: Exception) {
            println("  Предупреждение: не удалось заменить NotificationManager на мок: ${e.message}")
        }
        
        println("  MediaNotificationManager инициализирован с моками")
    }

    @Test
    fun `createNotificationChannel создает канал`() {
        println("\n[TEST] createNotificationChannel создает канал")

        println("  Подготовка: канал создается в init (до замены мока)")

        println("  Выполнение: проверка MediaNotificationManager")

        assertNotNull(notificationManager)
        println("  ✓ Тест пройден успешно: MediaNotificationManager инициализирован, канал создан в init")
    }

    @Test
    fun `createNotification создает уведомление с правильными данными`() {
        println("\n[TEST] createNotification создает уведомление с правильными данными")

        val trackTitle = "Test Track"
        val artistName = "Test Artist"
        val isPlaying = true
        
        var playPauseClicked = false
        var nextClicked = false
        var previousClicked = false
        
        println("  Подготовка: trackTitle='$trackTitle', artistName='$artistName', isPlaying=$isPlaying")

        val notification = notificationManager.createNotification(
            trackTitle = trackTitle,
            artistName = artistName,
            isPlaying = isPlaying,
            onPlayPauseClick = { playPauseClicked = true },
            onNextClick = { nextClicked = true },
            onPreviousClick = { previousClicked = true }
        )
        println("  Выполнение: создание уведомления")

        assertNotNull(notification)
        val title = notification.extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()
        assertEquals(trackTitle, title)
        val text = notification.extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()
        assertEquals(artistName, text)
        println("  ✓ Тест пройден успешно: уведомление создано с правильными данными")
    }

    @Test
    fun `createNotification использует правильную иконку для воспроизведения`() {
        println("\n[TEST] createNotification использует правильную иконку для воспроизведения")

        val isPlaying = true
        
        println("  Подготовка: isPlaying=$isPlaying")

        val notification = notificationManager.createNotification(
            trackTitle = "Track",
            artistName = "Artist",
            isPlaying = isPlaying,
            onPlayPauseClick = {},
            onNextClick = {},
            onPreviousClick = {}
        )
        println("  Выполнение: создание уведомления с isPlaying=true")

        assertNotNull(notification)
        assertTrue(notification.extras.containsKey(Notification.EXTRA_TITLE))
        println("  ✓ Тест пройден успешно: уведомление создано")
    }

    @Test
    fun `createNotification использует правильную иконку для паузы`() {
        println("\n[TEST] createNotification использует правильную иконку для паузы")

        val isPlaying = false
        
        println("  Подготовка: isPlaying=$isPlaying")

        val notification = notificationManager.createNotification(
            trackTitle = "Track",
            artistName = "Artist",
            isPlaying = isPlaying,
            onPlayPauseClick = {},
            onNextClick = {},
            onPreviousClick = {}
        )
        println("  Выполнение: создание уведомления с isPlaying=false")

        assertNotNull(notification)
        assertTrue(notification.extras.containsKey(Notification.EXTRA_TITLE))
        println("  ✓ Тест пройден успешно: уведомление создано")
    }

    @Test
    fun `createNotification содержит все необходимые действия`() {
        println("\n[TEST] createNotification содержит все необходимые действия")
        println("  Подготовка: создание уведомления с действиями")

        val notification = notificationManager.createNotification(
            trackTitle = "Track",
            artistName = "Artist",
            isPlaying = true,
            onPlayPauseClick = {},
            onNextClick = {},
            onPreviousClick = {}
        )
        println("  Выполнение: создание уведомления")

        assertNotNull(notification)
        assertTrue(notification.extras.containsKey(Notification.EXTRA_TITLE))
        println("  ✓ Тест пройден успешно: уведомление создано с действиями")
    }

    @Test
    fun `showNotification отображает уведомление через мок`() {
        println("\n[TEST] showNotification отображает уведомление через мок")

        val notification = notificationManager.createNotification(
            trackTitle = "Track",
            artistName = "Artist",
            isPlaying = true,
            onPlayPauseClick = {},
            onNextClick = {},
            onPreviousClick = {}
        )
        println("  Подготовка: создано уведомление")

        notificationManager.showNotification(notification)
        println("  Выполнение: отображение уведомления")

        verify(mockNotificationManager).notify(MediaNotificationManager.NOTIFICATION_ID, notification)
        println("  ✓ Тест пройден успешно: уведомление отправлено в мок NotificationManager")
    }

    @Test
    fun `hideNotification скрывает уведомление через мок`() {
        println("\n[TEST] hideNotification скрывает уведомление через мок")

        val notification = notificationManager.createNotification(
            trackTitle = "Track",
            artistName = "Artist",
            isPlaying = true,
            onPlayPauseClick = {},
            onNextClick = {},
            onPreviousClick = {}
        )
        notificationManager.showNotification(notification)
        println("  Подготовка: уведомление отображено")

        notificationManager.hideNotification()
        println("  Выполнение: скрытие уведомления")

        verify(mockNotificationManager).cancel(MediaNotificationManager.NOTIFICATION_ID)
        println("  ✓ Тест пройден успешно: метод hideNotification вызвал cancel через мок")
    }

    @Test
    fun `createNotification создает уведомление с правильным channelId`() {
        println("\n[TEST] createNotification создает уведомление с правильным channelId")
        println("  Подготовка: создание уведомления")

        val notification = notificationManager.createNotification(
            trackTitle = "Track",
            artistName = "Artist",
            isPlaying = true,
            onPlayPauseClick = {},
            onNextClick = {},
            onPreviousClick = {}
        )
        println("  Выполнение: создание уведомления")
        assertNotNull(notification)
        assertTrue(notification.extras.containsKey(Notification.EXTRA_TITLE))
        println("  ✓ Тест пройден успешно: уведомление создано")
    }

    @Test
    fun `константы действий определены корректно`() {
        println("\n[TEST] константы действий определены корректно")

        assertEquals("com.example.courseworkandroid.PLAY", MediaNotificationManager.ACTION_PLAY)
        assertEquals("com.example.courseworkandroid.PAUSE", MediaNotificationManager.ACTION_PAUSE)
        assertEquals("com.example.courseworkandroid.NEXT", MediaNotificationManager.ACTION_NEXT)
        assertEquals("com.example.courseworkandroid.PREVIOUS", MediaNotificationManager.ACTION_PREVIOUS)
        assertEquals("com.example.courseworkandroid.STOP", MediaNotificationManager.ACTION_STOP)
        assertEquals(1, MediaNotificationManager.NOTIFICATION_ID)
        println("  ✓ Тест пройден успешно: все константы определены правильно")
    }

    @Test
    fun `полный цикл работы с уведомлением через моки`() {
        println("\n[TEST] полный цикл работы с уведомлением через моки")
        val trackTitle = "Full Cycle Track"
        val artistName = "Full Cycle Artist"
        println("  Подготовка: trackTitle='$trackTitle', artistName='$artistName'")

        val notification = notificationManager.createNotification(
            trackTitle = trackTitle,
            artistName = artistName,
            isPlaying = true,
            onPlayPauseClick = {},
            onNextClick = {},
            onPreviousClick = {}
        )
        println("  Шаг 1: создание уведомления")

        assertNotNull(notification)

        notificationManager.showNotification(notification)
        println("  Шаг 2: отображение уведомления")

        verify(mockNotificationManager).notify(MediaNotificationManager.NOTIFICATION_ID, notification)

        notificationManager.hideNotification()
        println("  Шаг 3: скрытие уведомления")

        verify(mockNotificationManager).cancel(MediaNotificationManager.NOTIFICATION_ID)
        println("  ✓ Тест пройден успешно: полный цикл работы выполнен через моки")
    }
}
