package cl.duoc.museodelosmuseos.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

data class UserProfile(val id: Int, val displayName: String, val email: String, val role: String, val avatar: Int)

data class PreferenceEntity(
    val userId: Int,
    val notifications: Boolean = true,
    val reduceMotion: Boolean = false,
    val language: String = "Español"
)

@Entity(tableName = "museums")
data class MuseumEntity(
    @PrimaryKey val id: Int, val name: String, val country: String, val city: String,
    val description: String, val project: String, val lat: Double, val lon: Double,
    val virtualUrl: String = "https://example.org/visita-demo", val featured: Boolean = false
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: Int, val title: String, val category: String,
    val description: String, val price: Int, val stock: Int,
    val weightKg: Double, val imageKind: String, val active: Boolean = true
)

data class FavoriteEntity(val userId: Int, val museumId: Int)
data class CartEntity(val userId: Int, val productId: Int, val quantity: Int)

data class RequestEntity(
    val id: Int, val userId: Int, val title: String, val category: String,
    val amount: Int, val status: String, val createdAt: Long, val updatedAt: Long
)

@Entity(tableName = "scans", indices = [Index(value = ["userId", "code"], unique = true)])
data class ScanEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int, val code: String, val result: String, val createdAt: Long = System.currentTimeMillis()
)

data class NoticeEntity(
    val id: Int, val targetUserId: Int, val title: String, val message: String,
    val route: String, val createdAt: Long
)

@Dao
interface MuseoDao {
    @Query("SELECT * FROM museums ORDER BY name") suspend fun museums(): List<MuseumEntity>
    @Query("SELECT * FROM products ORDER BY title") suspend fun products(): List<ProductEntity>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun saveMuseums(museums: List<MuseumEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun saveProducts(products: List<ProductEntity>)
    @Query("DELETE FROM museums") suspend fun clearMuseums()
    @Query("DELETE FROM products") suspend fun clearProducts()

    @Query("SELECT * FROM scans WHERE userId = :userId ORDER BY createdAt DESC")
    fun scans(userId: Int): Flow<List<ScanEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addScan(scan: ScanEntity)
}

@Database(entities = [MuseumEntity::class, ProductEntity::class, ScanEntity::class], version = 1, exportSchema = false)
abstract class MuseoDatabase : RoomDatabase() {
    abstract fun dao(): MuseoDao

    companion object {
        @Volatile private var instance: MuseoDatabase? = null

        fun get(context: Context): MuseoDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, MuseoDatabase::class.java, "museo_gateway.db")
                .build().also { instance = it }
        }
    }
}
