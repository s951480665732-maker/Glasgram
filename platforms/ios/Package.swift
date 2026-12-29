// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "GlasgramIOS",
    platforms: [.iOS(.v17), .macOS(.v14)],
    products: [
        .library(name: "GlasgramIOS", targets: ["GlasgramIOS"])
    ],
    targets: [
        .target(
            name: "GlasgramIOS",
            path: ".",
            exclude: ["Info.plist", "GlasgramBridge.h"],
            sources: ["GlasgramApp.swift"]
        )
    ]
)
