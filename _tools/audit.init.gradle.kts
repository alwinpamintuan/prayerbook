// Temporary tasks for audit.py. Resolve each graph in its owning project.
import org.gradle.api.artifacts.component.ModuleComponentIdentifier
import org.gradle.api.artifacts.result.UnresolvedDependencyResult

gradle.beforeProject {
    val owner = this
    tasks.register("prayerbookOsvCoordinates") {
        doLast {
            val scopes = when (owner.path) {
                ":" -> listOf(owner.buildscript.configurations.getByName("classpath"))
                ":android" -> listOf("debug", "release", "debugAndroidTest", "debugUnitTest")
                    .map { owner.configurations.getByName("${it}RuntimeClasspath") }
                ":studio", ":core" -> listOf("runtimeClasspath", "testRuntimeClasspath")
                    .map { owner.configurations.getByName(it) }
                else -> error("Select audit scopes for ${owner.path}")
            }
            for (scope in scopes) {
                val graph = scope.incoming.resolutionResult
                graph.allDependencies.filterIsInstance<UnresolvedDependencyResult>().firstOrNull()?.let {
                    throw it.failure
                }
                val modules = graph.allComponents.map { it.id }.filterIsInstance<ModuleComponentIdentifier>()
                check(modules.isNotEmpty()) { "No external modules found in ${scope.name}" }
                for (module in modules) println("OSV\t${module.group}:${module.module}:${module.version}")
            }
        }
    }
}
