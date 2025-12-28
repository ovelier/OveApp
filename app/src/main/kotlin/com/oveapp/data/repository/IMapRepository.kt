package com.oveapp.data.repository

import com.oveapp.data.model.MapNode
import com.oveapp.data.model.MapEdge

interface IMapRepository {
    suspend fun getMapData(): Pair<List<MapNode>, List<MapEdge>>
}