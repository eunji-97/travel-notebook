package ing.travelnotebook

import ing.travelnotebook.common.ApiPaths
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping(ApiPaths.API)
class HealthController {

    @GetMapping("/health")
    fun health() = mapOf("status" to "ok")
}
