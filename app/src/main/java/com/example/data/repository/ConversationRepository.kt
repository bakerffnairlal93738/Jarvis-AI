package com.example.data.repository

import com.example.data.dao.ConversationDao
import com.example.data.model.ConversationEntity
import com.example.service.ChatMessageItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repository providing clean offline caching of the last 50 conversational exchanges
 * backed by the local Room database.
 */
class ConversationRepository(private val conversationDao: ConversationDao) {

    val cachedConversations: Flow<List<ChatMessageItem>> = conversationDao.getAllConversations().map { entities ->
        entities.takeLast(50).map { entity ->
            ChatMessageItem(
                role = entity.role,
                text = entity.text,
                timestamp = entity.timestamp,
                actionBadge = entity.actionBadge
            )
        }
    }

    suspend fun getLast50Conversations(): List<ChatMessageItem> {
        val list = conversationDao.getLast50Conversations()
        return list.reversed().map { entity ->
            ChatMessageItem(
                role = entity.role,
                text = entity.text,
                timestamp = entity.timestamp,
                actionBadge = entity.actionBadge
            )
        }
    }

    suspend fun cacheMessage(message: ChatMessageItem) {
        conversationDao.insertMessage(
            ConversationEntity(
                role = message.role,
                text = message.text,
                timestamp = message.timestamp,
                actionBadge = message.actionBadge
            )
        )
        conversationDao.trimToLast50()
    }

    suspend fun cacheExchange(userMessage: ChatMessageItem, assistantMessage: ChatMessageItem?) {
        conversationDao.insertMessage(
            ConversationEntity(
                role = userMessage.role,
                text = userMessage.text,
                timestamp = userMessage.timestamp,
                actionBadge = userMessage.actionBadge
            )
        )
        if (assistantMessage != null) {
            conversationDao.insertMessage(
                ConversationEntity(
                    role = assistantMessage.role,
                    text = assistantMessage.text,
                    timestamp = assistantMessage.timestamp,
                    actionBadge = assistantMessage.actionBadge
                )
            )
        }
        conversationDao.trimToLast50()
    }

    suspend fun cacheAll(messages: List<ChatMessageItem>) {
        val last50 = messages.takeLast(50)
        conversationDao.insertMessages(last50.map {
            ConversationEntity(
                role = it.role,
                text = it.text,
                timestamp = it.timestamp,
                actionBadge = it.actionBadge
            )
        })
        conversationDao.trimToLast50()
    }

    suspend fun clearHistory() {
        conversationDao.clearAll()
    }
}
