package com.smsempire.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * Contact Entity
 * Represents a single contact in the database
 */
@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val phoneNumber: String,
    val groupId: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Contact Group Entity
 * Group contacts for targeted campaigns
 */
@Entity(tableName = "contact_groups")
data class ContactGroup(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Campaign Entity
 * Represents an SMS campaign
 */
@Entity(tableName = "campaigns")
data class Campaign(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val message: String,
    val scheduledTime: Long? = null,
    val isRecurring: Boolean = false,
    val recurrencePattern: String? = null, // DAILY, WEEKLY, MONTHLY
    val status: CampaignStatus = CampaignStatus.DRAFT,
    val totalRecipients: Int = 0,
    val sentCount: Int = 0,
    val failedCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class CampaignStatus {
    DRAFT,
    SCHEDULED,
    RUNNING,
    COMPLETED,
    FAILED,
    CANCELLED
}

/**
 * SMS Log Entity
 * Tracks all sent messages
 */
@Entity(tableName = "sms_logs")
data class SMSLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val campaignId: Long? = null,
    val contactId: Long,
    val contactName: String,
    val phoneNumber: String,
    val message: String,
    val status: SMSStatus = SMSStatus.PENDING,
    val segments: Int = 1,
    val sentAt: Long? = null,
    val deliveredAt: Long? = null,
    val errorMessage: String? = null
)

enum class SMSStatus {
    PENDING,
    SENT,
    DELIVERED,
    FAILED,
    CANCELLED
}

/**
 * Message Template Entity
 * Reusable message templates
 */
@Entity(tableName = "templates")
data class MessageTemplate(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val content: String,
    val category: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
