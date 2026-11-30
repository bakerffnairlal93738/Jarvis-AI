package com.example.data.repository

import com.example.data.dao.ConversationDao
import com.example.data.model.ConversationEntity
import com.example.service.ChatMessageItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repository providing persistent Room database storage for full scrollable chat history
 * as well as offline 50-exchange cache helpers.
 */
class ConversationRepository(private val conversationDao: ConversationDao) {

    val allConversations: Flow<List<ChatMessageItem>> = conversationDao.getAllConversations().map { entities ->
        entities.map { entity ->
            ChatMessageItem(
                id = entity.id,
                role = entity.role,
                text = entity.text,
                timestamp = entity.timestamp,
                actionBadge = entity.actionBadge
            )
        }
    }

    val cachedConversations: Flow<List<ChatMessageItem>> = conversationDao.getAllConversations().map { entities ->
        entities.takeLast(50).map { entity ->
            ChatMessageItem(
                id = entity.id,
                role = entity.role,
                text = entity.text,
                timestamp = entity.timestamp,
                actionBadge = entity.actionBadge
            )
        }
    }

    fun searchConversations(query: String): Flow<List<ChatMessageItem>> =
        conversationDao.searchConversations(query).map { entities ->
            entities.map { entity ->
                ChatMessageItem(
                    id = entity.id,
                    role = entity.role,
                    text = entity.text,
                    timestamp = entity.timestamp,
                    actionBadge = entity.actionBadge
                )
            }
        }

    suspend fun getAllConversationsOnce(): List<ChatMessageItem> {
        return conversationDao.getAllConversationsOnce().map { entity ->
            ChatMessageItem(
                id = entity.id,
                role = entity.role,
                text = entity.text,
                timestamp = entity.timestamp,
                actionBadge = entity.actionBadge
            )
        }
    }

    suspend fun saveMessage(message: ChatMessageItem): Long {
        return conversationDao.insertMessage(
            ConversationEntity(
                id = message.id,
                role = message.role,
                text = message.text,
                timestamp = message.timestamp,
                actionBadge = message.actionBadge
            )
        )
    }

    suspend fun saveExchange(userMessage: ChatMessageItem, assistantMessage: ChatMessageItem?) {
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
    }

    suspend fun syncAllIfEmpty(messages: List<ChatMessageItem>) {
        if (messages.isEmpty()) return
        if (conversationDao.getAllConversationsOnce().isEmpty()) {
            conversationDao.insertMessages(messages.map {
                ConversationEntity(
                    role = it.role,
                    text = it.text,
                    timestamp = it.timestamp,
                    actionBadge = it.actionBadge
                )
            })
        }
    }

    suspend fun deleteMessage(id: Long) {
        if (id > 0L) {
            conversationDao.deleteMessageById(id)
        }
    }

    suspend fun getLast50Conversations(): List<ChatMessageItem> {
        val list = conversationDao.getLast50Conversations()
        return list.reversed().map { entity ->
            ChatMessageItem(
                id = entity.id,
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
