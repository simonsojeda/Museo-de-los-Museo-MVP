package cl.duoc.museodelosmuseos.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

interface CatalogStore {
    suspend fun read(): PublicCatalog
    suspend fun replace(catalog: PublicCatalog)
    fun scans(userId: Int): Flow<List<ScanEntity>>
    suspend fun addScan(scan: ScanEntity)
}

class RoomCatalogStore(private val database: MuseoDatabase) : CatalogStore {
    private val dao = database.dao()

    override suspend fun read() = database.withTransaction { PublicCatalog(dao.museums(), dao.products()) }

    override suspend fun replace(catalog: PublicCatalog) {
        database.withTransaction {
            dao.clearMuseums()
            dao.saveMuseums(catalog.museums)
            dao.clearProducts()
            dao.saveProducts(catalog.products)
        }
    }

    override fun scans(userId: Int) = dao.scans(userId)
    override suspend fun addScan(scan: ScanEntity) = dao.addScan(scan)
}
