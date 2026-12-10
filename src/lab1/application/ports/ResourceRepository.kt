package lab1.application.ports

import lab1.domain.Resource
import lab1.domain.ResourcePath

interface ResourceRepository {
    fun find(path: ResourcePath): Resource?
}
