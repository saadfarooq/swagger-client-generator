/**
 * Standalone task to update the root Package.swift file
 * Usage: ./gradlew updatePackageSwift
 */
fun main() {
    println("🔄 Updating root Package.swift...")
    
    val generator = PackageSwiftGenerator()
    generator.updateRootPackageSwift()
    
    println("✅ Package.swift update completed!")
}