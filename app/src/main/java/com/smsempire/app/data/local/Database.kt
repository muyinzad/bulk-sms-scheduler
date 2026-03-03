package com.smsempire.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.smsempire.app.data.model.*

/**
 * App Database
 * Room database for local storage
 */
@Database(
    entities = [
        Contact::class,
        ContactGroup::class,
        Campaign::class,
        SMSLog::class,
        MessageTemplate::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun contactDao(): ContactDao
    abstract fun campaignDao(): CampaignDao
    abstract fun smsLogDao(): SMSLogDao
    abstract fun templateDao(): TemplateDao
    
    companion object {
        private const val DATABASE_NAME = "sms_empire_db"
        
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

/**
 * Contact DAO
 * Data Access Object for contacts
 */
@Dao
interface ContactDao {
    @Query("SELECT * FROM contacts ORDER BY name ASC")
    suspend fun getAllContacts(): List<Contact>
    
    @Query("SELECT * FROM contacts WHERE groupId = :groupId")
    suspend fun getContactsByGroup(groupId: Long): List<Contact>
    
    @Query("SELECT * FROM contacts WHERE id = :id")
    suspend fun getContactById(id: Long): Contact?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: Contact): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContacts(contacts: List<Contact>)
    
    @Update
    suspend fun updateContact(contact: Contact)
    
    @Delete
    suspend fun deleteContact(contact: Contact)
    
    @Query("DELETE FROM contacts WHERE id IN (:ids)")
    suspend fun deleteContactsByIds(ids: List<Long>)
    
    @Query("SELECT COUNT(*) FROM contacts")
    suspend fun getContactCount(): Int
}

/**
 * Campaign DAO
 * Data Access Object for campaigns
 */
@Dao
interface CampaignDao {
    @Query("SELECT * FROM campaigns ORDER BY createdAt DESC")
    suspend fun getAllCampaigns(): List<Campaign>
    
    @Query("SELECT * FROM campaigns WHERE status = :status")
    suspend fun getCampaignsByStatus(status: CampaignStatus): List<Campaign>
    
    @Query("SELECT * FROM campaigns WHERE id = :id")
    suspend fun getCampaignById(id: Long): Campaign?
    
    @Query("SELECT * FROM campaigns WHERE scheduledTime IS NOT NULL AND status = 'SCHEDULED' AND scheduledTime <= :time")
    suspend fun getDueCampaigns(time: Long): List<Campaign>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaign(campaign: Campaign): Long
    
    @Update
    suspend fun updateCampaign(campaign: Campaign)
    
    @Delete
    suspend fun deleteCampaign(campaign: Campaign)
}

/**
 * SMS Log DAO
 * Data Access Object for SMS logs
 */
@Dao
interface SMSLogDao {
    @Query("SELECT * FROM sms_logs ORDER BY sentAt DESC")
    suspend fun getAllLogs(): List<SMSLog>
    
    @Query("SELECT * FROM sms_logs WHERE campaignId = :campaignId")
    suspend fun getLogsByCampaign(campaignId: Long): List<SMSLog>
    
    @Query("SELECT * FROM sms_logs WHERE status = :status")
    suspend fun getLogsByStatus(status: SMSStatus): List<SMSLog>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SMSLog): Long
    
    @Update
    suspend fun updateLog(log: SMSLog)
    
    @Query("UPDATE sms_logs SET status = :status WHERE id = :id")
    suspend fun updateLogStatus(id: Long, status: SMSStatus)
    
    @Query("SELECT COUNT(*) FROM sms_logs WHERE campaignId = :campaignId AND status = :status")
    suspend fun getLogCountByStatus(campaignId: Long, status: SMSStatus): Int
}

/**
 * Template DAO
 * Data Access Object for message templates
 */
@Dao
interface TemplateDao {
    @Query("SELECT * FROM templates ORDER BY createdAt DESC")
    suspend fun getAllTemplates(): List<MessageTemplate>
    
    @Query("SELECT * FROM templates WHERE category = :category")
    suspend fun getTemplatesByCategory(category: String): List<MessageTemplate>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplate(template: MessageTemplate): Long
    
    @Update
    suspend fun updateTemplate(template: MessageTemplate)
    
    @Delete
    suspend fun deleteTemplate(template: MessageTemplate)
}
