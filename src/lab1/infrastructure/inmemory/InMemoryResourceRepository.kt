package lab1.infrastructure.inmemory

import lab1.application.ports.ResourceRepository
import lab1.domain.Resource
import lab1.domain.ResourcePath

class InMemoryResourceRepository(resources: Collection<Resource>) : ResourceRepository {
    private val byPath: Map<ResourcePath, Resource> = resources.associateBy { it.path }

    override fun find(path: ResourcePath): Resource? = byPath[path]
}
