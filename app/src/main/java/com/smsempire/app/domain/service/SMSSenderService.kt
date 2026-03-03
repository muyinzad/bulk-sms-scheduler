package com.smsempire.app.domain.service

import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.telephony.SmsManager
import com.smsempire.app.data.model.SMSLog
import com.smsempire.app.data.model.SMSStatus
import com.smsempire.app.data.local.SMSLogDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.CopyOnWriteArrayList
import javax.inject.Inject
import javax.inject.Singleton

/**
 * SMS Service
 * Handles native SMS sending with segmentation
 */
@Singleton
class SMSSenderService @Inject constructor(
    private val context: Context,
    private val smsLogDao: SMSLogDao
) {
    private val sentIntents = CopyOnWriteArrayList<PendingIntent>()
    
    /**
     * Send SMS to a single recipient
     * Handles multi-part messages automatically
     */
    suspend fun sendSMS(
        phoneNumber: String,
        message: String,
        campaignId: Long? = null,
        contactId: Long = 0,
        contactName: String = ""
    ): Result<SMSLog> = withContext(Dispatchers.IO) {
        try {
            // Create log entry
            val logId = smsLogDao.insertLog(
                SMSLog(
                    campaignId = campaignId,
                    contactId = contactId,
                    contactName = contactName,
                    phoneNumber = phoneNumber,
                    message = message,
                    status = SMSStatus.PENDING,
                    segments = calculateSegments(message)
                )
            )
            
            // Get SMS manager
            val smsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }
            
            // Check if message needs segmentation
            val segments = smsManager.divideMessage(message)
            
            if (segments.size > 1) {
                // Send multi-part SMS
                val sentIntents = mutableListOf<PendingIntent>()
                
                segments.forEachIndexed { index, part ->
                    val sentIntent = PendingIntent.getBroadcast(
                        context,
                        (logId + index).toInt(),
                        Intent("SMS_SENT").putExtra("log_id", logId),
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    sentIntents.add(sentIntent)
                    
                    smsManager.sendTextMessage(
                        phoneNumber,
                        null,
                        part,
                        sentIntent,
                        null
                    )
                }
                
                // Update log status
                smsLogDao.updateLogStatus(logId, SMSStatus.SENT)
                
                Result.success(
                    SMSLog(
                        id = logId,
                        campaignId = campaignId,
                        contactId = contactId,
                        contactName = contactName,
                        phoneNumber = phoneNumber,
                        message = message,
                        status = SMSStatus.SENT,
                        segments = segments.size,
                        sentAt = System.currentTimeMillis()
                    )
                )
            } else {
                // Send single SMS
                val sentIntent = PendingIntent.getBroadcast(
                    context,
                    logId.toInt(),
                    Intent("SMS_SENT").putExtra("log_id", logId),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                
                smsManager.sendTextMessage(
                    phoneNumber,
                    null,
                    message,
                    sentIntent,
                    null
                )
                
                smsLogDao.updateLogStatus(logId, SMSStatus.SENT)
                
                Result.success(
                    SMSLog(
                        id = logId,
                        campaignId = campaignId,
                        contactId = contactId,
                        contactName = contactName,
                        phoneNumber = phoneNumber,
                        message = message,
                        status = SMSStatus.SENT,
                        segments = 1,
                        sentAt = System.currentTimeMillis()
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Send bulk SMS to multiple recipients
     */
    suspend fun sendBulkSMS(
        recipients: List<Pair<String, String>>, // Pair<phoneNumber, name>
        message: String,
        campaignId: Long? = null
    ): List<Result<SMSLog>> = withContext(Dispatchers.IO) {
        recipients.map { (phone, name) ->
            sendSMS(
                phoneNumber = phone,
                message = message,
                campaignId = campaignId,
                contactName = name
            )
        }
    }
    
    /**
     * Calculate message segments based on GSM/Unicode
     */
    private fun calculateSegments(message: String): Int {
        val isUnicode = message.any { it.code > 0xFF }
        
        return if (isUnicode) {
            // Unicode: 70 chars per segment, 67 after first
            when {
                message.length <= 70 -> 1
                else -> 1 + ((message.length - 70) / 67)
            }
        } else {
            // GSM: 160 chars per segment, 153 after first
            when {
                message.length <= 160 -> 1
                else -> 1 + ((message.length - 160) / 153)
            }
        }
    }
    
    /**
     * Check if SMS permission is granted
     */
    fun hasSMEPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }
}

/**
 * SMS Sent Broadcast Receiver
 * Listens for SMS sent confirmation
 */
class SMSSentReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        when (resultCode) {
            Activity.RESULT_OK -> {
                // SMS sent successfully
                val logId = intent?.getLongExtra("log_id", -1) ?: return
                // Update database
            }
            else -> {
                // SMS failed
                val errorCode = resultCode
                // Handle error
            }
        }
    }
}
