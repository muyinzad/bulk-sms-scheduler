package com.smsempire.app.domain.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.smsempire.app.data.local.CampaignDao
import com.smsempire.app.data.model.Campaign
import com.smsempire.app.data.model.CampaignStatus
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Campaign Scheduler Service
 * Handles scheduling and recurring campaigns
 */
@Singleton
class CampaignScheduler @Inject constructor(
    private val context: Context,
    private val campaignDao: CampaignDao,
    private val smsSenderService: SMSSenderService
) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    
    /**
     * Schedule a campaign for future delivery
     */
    fun scheduleCampaign(campaign: Campaign) {
        val scheduledTime = campaign.scheduledTime ?: return
        
        val intent = Intent(context, CampaignTriggerReceiver::class.java).apply {
            putExtra("campaign_id", campaign.id)
        }
        
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            campaign.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Schedule alarm
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                scheduledTime,
                pendingIntent
            )
        } else {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                scheduledTime,
                pendingIntent
            )
        }
    }
    
    /**
     * Cancel a scheduled campaign
     */
    fun cancelCampaign(campaignId: Long) {
        val intent = Intent(context, CampaignTriggerReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            campaignId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
    
    /**
     * Schedule recurring campaign
     */
    fun scheduleRecurringCampaign(campaign: Campaign) {
        // Calculate next occurrence based on recurrence pattern
        val nextTime = calculateNextOccurrence(
            campaign.scheduledTime ?: return,
            campaign.recurrencePattern ?: return
        )
        
        val recurringCampaign = campaign.copy(scheduledTime = nextTime)
        scheduleCampaign(recurringCampaign)
    }
    
    /**
     * Calculate next occurrence for recurring campaigns
     */
    private fun calculateNextOccurrence(currentTime: Long, pattern: String): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = currentTime
        }
        
        when (pattern) {
            "DAILY" -> calendar.add(Calendar.DAY_OF_MONTH, 1)
            "WEEKLY" -> calendar.add(Calendar.WEEK_OF_YEAR, 1)
            "MONTHLY" -> calendar.add(Calendar.MONTH, 1)
        }
        
        return calendar.timeInMillis
    }
    
    /**
     * Execute scheduled campaign
     */
    suspend fun executeCampaign(campaignId: Long) {
        val campaign = campaignDao.getCampaignById(campaignId) ?: return
        
        // Update status to running
        campaignDao.updateCampaign(campaign.copy(status = CampaignStatus.RUNNING))
        
        // TODO: Get contacts and send SMS
        // This would typically:
        // 1. Get contacts for the campaign
        // 2. Send bulk SMS
        // 3. Update campaign stats
        
        // If recurring, schedule next occurrence
        if (campaign.isRecurring) {
            scheduleRecurringCampaign(campaign)
        } else {
            // Mark as completed
            campaignDao.updateCampaign(
                campaign.copy(status = CampaignStatus.COMPLETED)
            )
        }
    }
}

/**
 * Broadcast Receiver for scheduled campaign triggers
 */
class CampaignTriggerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        val campaignId = intent?.getLongExtra("campaign_id", -1) ?: return
        
        // TODO: Execute campaign using WorkManager or Coroutines
        // This would typically launch a coroutine to process the campaign
    }
}
