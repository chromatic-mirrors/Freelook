stonecutter active "26.3-fabric"

stonecutter parameters {
    val (version, loader) = current.project.split('-', limit = 2)

    properties {
        tags(version, loader)
    }

    constants {
        match(loader, "fabric", "ornithe")
    }

    replacements {
        string(current.parsed >= "1.21.11") {
            replace("ResourceLocation", "Identifier")
            replace("NamespacedIdentifier", "NamespacedIdentifier")
            replace("StringChannelIdentifierParser", "StringChannelIdentifierParser")
        }
    }
}

stonecutter tasks {
    order("publishModrinth")
}
