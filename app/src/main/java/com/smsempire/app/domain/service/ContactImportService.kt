package com.smsempire.app.domain.service

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import com.smsempire.app.data.local.ContactDao
import com.smsempire.app.data.model.Contact
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.poi.ss.usermodel.WorkbookFactory
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Contact Import Service
 * Handles importing contacts from CSV, Excel, and device contacts
 */
@Singleton
class ContactImportService @Inject constructor(
    private val context: Context,
    private val contactDao: ContactDao
) {
    
    /**
     * Import contacts from CSV file
     */
    suspend fun importFromCSV(uri: Uri): Result<List<Contact>> = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(Exception("Cannot open file"))
            
            val contacts = mutableListOf<Contact>()
            
            inputStream.bufferedReader().useLines { lines ->
                val header = lines.firstOrNull()?.split(",") ?: emptyList()
                
                lines.drop(1).forEach { line ->
                    val values = line.split(",")
                    if (values.size >= 2) {
                        // Try to map columns
                        val name = values.getOrNull(header.indexOf("name")) 
                            ?: values.getOrNull(0) 
                            ?: "Unknown"
                        val phone = values.getOrNull(header.indexOf("phone"))
                            ?: values.getOrNull(1)
                            ?: values.getOrNull(2)
                            ?: ""
                        
                        if (phone.isNotBlank()) {
                            contacts.add(
                                Contact(
                                    name = name.trim(),
                                    phoneNumber = phone.trim().replace(Regex("[^0-9+]"), "")
                                )
                            )
                        }
                    }
                }
            }
            
            // Insert into database
            contactDao.insertContacts(contacts)
            
            Result.success(contacts)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Import contacts from Excel file (.xlsx, .xls)
     */
    suspend fun importFromExcel(uri: Uri): Result<List<Contact>> = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(Exception("Cannot open file"))
            
            val workbook = WorkbookFactory.create(inputStream)
            val sheet = workbook.getSheetAt(0)
            
            val contacts = mutableListOf<Contact>()
            
            // Get header row
            val headerRow = sheet.getRow(0)
            val nameIndex = findColumnIndex(headerRow, "name", "Name", "CONTACT")
            val phoneIndex = findColumnIndex(headerRow, "phone", "Phone", "NUMBER", "Mobile")
            
            // Process data rows
            for (i in 1..sheet.lastRowNum) {
                val row = sheet.getRow(i) ?: continue
                
                val name = row.getCell(nameIndex)?.toString()?.trim() ?: continue
                val phone = row.getCell(phoneIndex)?.toString()?.trim()?.replace(Regex("[^0-9+]"), "")
                    ?: continue
                
                if (phone.isNotBlank()) {
                    contacts.add(
                        Contact(
                            name = name,
                            phoneNumber = phone
                        )
                    )
                }
            }
            
            workbook.close()
            inputStream.close()
            
            // Insert into database
            contactDao.insertContacts(contacts)
            
            Result.success(contacts)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Import contacts from device
     */
    suspend fun importFromDevice(): Result<List<Contact>> = withContext(Dispatchers.IO) {
        try {
            val contacts = mutableListOf<Contact>()
            
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            )
            
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                null
            )?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val phoneIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                
                while (cursor.moveToNext()) {
                    val name = cursor.getString(nameIndex)
                    val phone = cursor.getString(phoneIndex)?.replace(Regex("[^0-9+]"), "")
                    
                    if (!name.isNullOrBlank() && !phone.isNullOrBlank()) {
                        contacts.add(
                            Contact(
                                name = name,
                                phoneNumber = phone
                            )
                        )
                    }
                }
            }
            
            // Insert into database
            contactDao.insertContacts(contacts)
            
            Result.success(contacts)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Find column index by name
     */
    private fun findColumnIndex(row: org.apache.poi.ss.usermodel.Row, vararg possibleNames: String): Int {
        possibleNames.forEach { name ->
            for (i in 0..row.lastCellNum) {
                val cell = row.getCell(i)
                if (cell?.toString()?.equals(name, ignoreCase = true) == true) {
                    return i
                }
            }
        }
        return 0
    }
    
    /**
     * Export contacts to CSV
     */
    suspend fun exportToCSV(contacts: List<Contact>): String {
        return buildString {
            appendLine("Name,Phone")
            contacts.forEach { contact ->
                appendLine("${contact.name},${contact.phoneNumber}")
            }
        }
    }
}
