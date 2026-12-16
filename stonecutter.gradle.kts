stonecutter active "26.4-fabric"

stonecutter parameters {
    val (version, loader) = current.project.split('-', limit = 2)

    properties {
        tags(version, loader)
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
