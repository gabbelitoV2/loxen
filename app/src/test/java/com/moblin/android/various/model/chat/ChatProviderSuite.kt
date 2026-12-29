package com.moblin.android.various.model.chat

import com.moblin.android.common.various.RgbColor
import com.moblin.android.runMainTest
import com.moblin.android.various.ChatPost
import com.moblin.android.various.ChatPostState
import com.moblin.android.various.model.maximumNumberOfChatMessages
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

data class SenderPost(
    val user: String?,
    var hasDisplayName: Boolean = true,
    var deleted: Boolean = false,
)

data class RecentSenderNamesCase(
    val name: String,
    val posts: List<SenderPost>,
    var pendingPosts: List<SenderPost> = emptyList(),
    val names: List<String>,
) {
    val testDescription: String
        get() = name
}

@RunWith(RobolectricTestRunner::class)
class ChatProviderSuite {
    private fun makePost(id: Int): ChatPost {
        return ChatPost(
            id = id,
            messageId = null,
            displayName = "user",
            user = "user",
            userId = null,
            userColor = RgbColor(red = 0, green = 0, blue = 0),
            userBadges = emptyList(),
            segments = emptyList(),
            timestamp = "",
            timestampTime = Instant.now(),
            isAction = false,
            isSubscriber = false,
            bits = null,
            highlight = null,
            live = true,
            filter = null,
            platform = null,
            sourceChannelIcon = null,
            isFromOtherChannel = false,
            state = ChatPostState(),
        )
    }

    @Test
    fun oldestPostFirst() = runMainTest {
        val chat = ChatProvider()
        for (id in 0 until 3) {
            chat.appendMessage(post = makePost(id = id))
        }
        chat.update()
        assertEquals(listOf(0, 1, 2), chat.posts.value.map { it.id })
    }

    @Test
    fun dropsOldestWhenFull() = runMainTest {
        val chat = ChatProvider()
        for (id in 0 until maximumNumberOfChatMessages + 10) {
            chat.appendMessage(post = makePost(id = id))
        }
        chat.update()
        assertEquals(maximumNumberOfChatMessages, chat.posts.value.size)
        assertEquals(10, chat.posts.value.firstOrNull()?.id)
        assertEquals(maximumNumberOfChatMessages + 9, chat.posts.value.lastOrNull()?.id)
    }

    @Test
    fun pausedKeepsPostsUntilEndReached() = runMainTest {
        val chat = ChatProvider()
        chat.appendMessage(post = makePost(id = 0))
        chat.update()
        chat.pause()
        chat.appendMessage(post = makePost(id = 1))
        chat.appendMessage(post = makePost(id = 2))
        chat.update()
        assertTrue(chat.paused.value)
        assertEquals(2, chat.pausedPostsCount.value)
        assertEquals(listOf(0), chat.posts.value.map { it.id })
        chat.endReachedWhenPaused()
        assertFalse(chat.paused.value)
        assertEquals(listOf(0, 1, 2), chat.posts.value.map { it.id })
    }

    @Test
    fun pausedDropsOldestWhenFull() = runMainTest {
        val chat = ChatProvider()
        chat.pause()
        val count = 2 * maximumNumberOfChatMessages + 10
        for (id in 0 until count) {
            chat.appendMessage(post = makePost(id = id))
        }
        chat.update()
        assertEquals(2 * maximumNumberOfChatMessages, chat.pausedPostsCount.value)
        chat.endReachedWhenPaused()
        assertEquals(maximumNumberOfChatMessages, chat.posts.value.size)
        assertEquals(count - maximumNumberOfChatMessages, chat.posts.value.firstOrNull()?.id)
        assertEquals(count - 1, chat.posts.value.lastOrNull()?.id)
    }

    private fun makeSenderPost(senderPost: SenderPost): ChatPost {
        val post = ChatPost(
            id = 0,
            messageId = null,
            displayName = if (senderPost.hasDisplayName) senderPost.user?.uppercase() else null,
            user = senderPost.user,
            userId = null,
            userColor = RgbColor(red = 0, green = 0, blue = 0),
            userBadges = emptyList(),
            segments = emptyList(),
            timestamp = "",
            timestampTime = Instant.now(),
            isAction = false,
            isSubscriber = false,
            bits = null,
            highlight = null,
            live = true,
            filter = null,
            platform = null,
            sourceChannelIcon = null,
            isFromOtherChannel = false,
            state = ChatPostState(),
        )
        post.state.deleted.value = senderPost.deleted
        return post
    }

    private fun makeChat(testCase: RecentSenderNamesCase): ChatProvider {
        val chat = ChatProvider()
        for (post in testCase.posts) {
            chat.appendMessage(post = makeSenderPost(post))
        }
        chat.update()
        for (post in testCase.pendingPosts) {
            chat.appendMessage(post = makeSenderPost(post))
        }
        return chat
    }

    @Test
    fun recentSenderNames() = runMainTest {
        val testCases = listOf(
            RecentSenderNamesCase(name = "no chat", posts = emptyList(), names = emptyList()),
            RecentSenderNamesCase(
                name = "newest first",
                posts = listOf(SenderPost(user = "a"), SenderPost(user = "b"), SenderPost(user = "c")),
                names = listOf("C", "B", "A"),
            ),
            RecentSenderNamesCase(
                name = "duplicates removed",
                posts = listOf(SenderPost(user = "a"), SenderPost(user = "b"), SenderPost(user = "a")),
                names = listOf("A", "B"),
            ),
            RecentSenderNamesCase(
                name = "deleted skipped",
                posts = listOf(SenderPost(user = "a"), SenderPost(user = "b", deleted = true)),
                names = listOf("A"),
            ),
            RecentSenderNamesCase(
                name = "without user skipped",
                posts = listOf(SenderPost(user = "a"), SenderPost(user = null)),
                names = listOf("A"),
            ),
            RecentSenderNamesCase(
                name = "without display name skipped",
                posts = listOf(SenderPost(user = "a"), SenderPost(user = "b", hasDisplayName = false)),
                names = listOf("A"),
            ),
            RecentSenderNamesCase(
                name = "pending posts skipped",
                posts = listOf(SenderPost(user = "a")),
                pendingPosts = listOf(SenderPost(user = "b")),
                names = listOf("A"),
            ),
            RecentSenderNamesCase(
                name = "at most 10",
                posts = (0 until 15).map { SenderPost(user = "u$it") },
                names = (5 until 15).reversed().map { "U$it" },
            ),
        )
        for (testCase in testCases) {
            val chat = makeChat(testCase)
            assertEquals(testCase.names, chat.recentSenderNames(maximum = 10))
        }
    }
}
