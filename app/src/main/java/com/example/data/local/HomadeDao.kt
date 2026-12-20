package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HomadeDao {

    @Query("SELECT * FROM listings ORDER BY isUserCreated DESC, isFeatured DESC, rating DESC, createdAt DESC")
    fun observeListings(): Flow<List<ListingEntity>>

    @Query("SELECT COUNT(*) FROM listings")
    suspend fun countListings(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListings(listings: List<ListingEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListing(listing: ListingEntity)

    @Query("UPDATE listings SET isWishlisted = :wishlisted WHERE id = :listingId")
    suspend fun setWishlisted(listingId: String, wishlisted: Boolean)

    @Query("SELECT * FROM bookings ORDER BY createdAt DESC")
    fun observeBookings(): Flow<List<BookingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookings(bookings: List<BookingEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity)

    @Query("SELECT * FROM message_threads ORDER BY lastTimestamp DESC")
    fun observeThreads(): Flow<List<MessageThreadEntity>>

    @Query("SELECT * FROM message_threads WHERE id = :threadId LIMIT 1")
    suspend fun getThreadById(threadId: String): MessageThreadEntity?

    @Query("SELECT * FROM message_threads WHERE listingId = :listingId LIMIT 1")
    suspend fun getThreadByListingId(listingId: String): MessageThreadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThreads(threads: List<MessageThreadEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThread(thread: MessageThreadEntity)

    @Query("UPDATE message_threads SET lastMessage = :message, lastTimestamp = :timestamp, unreadCount = :unread WHERE id = :threadId")
    suspend fun updateThreadPreview(threadId: String, message: String, timestamp: Long, unread: Int)

    @Query("UPDATE message_threads SET unreadCount = 0 WHERE id = :threadId")
    suspend fun markThreadRead(threadId: String)

    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun observeAllMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<ChatMessageEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)
}
