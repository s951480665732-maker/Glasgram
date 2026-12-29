import SwiftUI

enum GlasgramVisualStyle: String, CaseIterable, Identifiable {
    case frutigerAero = "Frutiger Aero"
    case liquidGlass3 = "Жидкое стекло 3"
    case material3 = "Material Design 3"
    var id: String { rawValue }
}

struct GlasgramIconOption: Identifiable {
    let id: String
    let title: String
    let group: String
    let color: Color
}

let glasgramIcons: [GlasgramIconOption] = [
    .init(id: "tg_classic", title: "Telegram", group: "Telegram", color: Color(red: 0.16, green: 0.66, blue: 0.92)),
    .init(id: "aero_red", title: "Red", group: "Frutiger Aero", color: .red),
    .init(id: "aero_blue", title: "Blue", group: "Frutiger Aero", color: Color(red: 0.04, green: 0.40, blue: 0.84)),
    .init(id: "aero_green", title: "Green", group: "Frutiger Aero", color: .green),
    .init(id: "aero_yellow", title: "Yellow", group: "Frutiger Aero", color: .yellow),
    .init(id: "aero_pink", title: "Pink", group: "Frutiger Aero", color: .pink),
    .init(id: "aero_purple", title: "Purple", group: "Frutiger Aero", color: .purple),
    .init(id: "aero_orange", title: "Orange", group: "Frutiger Aero", color: .orange),
    .init(id: "aero_teal", title: "Teal", group: "Frutiger Aero", color: .teal),
    .init(id: "lg3_ice", title: "Ice", group: "Liquid Glass 3", color: Color(red: 0.36, green: 0.66, blue: 0.97)),
    .init(id: "lg3_obsidian", title: "Obsidian", group: "Liquid Glass 3", color: Color(red: 0.12, green: 0.16, blue: 0.24)),
    .init(id: "lg3_aurora", title: "Aurora", group: "Liquid Glass 3", color: Color(red: 0.49, green: 0.38, blue: 0.99)),
    .init(id: "lg3_prism", title: "Prism", group: "Liquid Glass 3", color: Color(red: 0.93, green: 0.28, blue: 0.60)),
    .init(id: "md3_lavender", title: "Lavender", group: "Material Design 3", color: Color(red: 0.40, green: 0.31, blue: 0.64)),
    .init(id: "md3_ocean", title: "Ocean", group: "Material Design 3", color: Color(red: 0.00, green: 0.38, blue: 0.64)),
    .init(id: "md3_sage", title: "Sage", group: "Material Design 3", color: Color(red: 0.11, green: 0.42, blue: 0.24)),
    .init(id: "md3_coral", title: "Coral", group: "Material Design 3", color: Color(red: 0.73, green: 0.18, blue: 0.22))
]

@main
struct GlasgramApp: App {
    @State private var style: GlasgramVisualStyle = .frutigerAero
    @State private var selectedIcon: String = "aero_blue"

    var body: some Scene {
        WindowGroup {
            TabView {
                NavigationStack {
                    List {
                        Section("Стиль интерфейса") {
                            Picker("Стиль", selection: $style) {
                                ForEach(GlasgramVisualStyle.allCases) { s in
                                    Text(s.rawValue).tag(s)
                                }
                            }
                        }
                        Section("Glasgram") {
                            Label("Эффекты на кружки", systemImage: "video.circle.fill")
                            Label("Панель звуков для ГС", systemImage: "waveform.circle.fill")
                            Label("Приватность / Ghost Mode", systemImage: "eye.slash.fill")
                            Label("Бейджи пользователей (GitHub JSON)", systemImage: "checkmark.seal.fill")
                            Label("Плагины Glasgram (Rust)", systemImage: "puzzlepiece.extension.fill")
                        }
                    }
                    .navigationTitle("Glasgram")
                }
                .tabItem { Label("Чаты", systemImage: "bubble.left.and.bubble.right.fill") }

                NavigationStack {
                    ScrollView {
                        LazyVGrid(columns: [GridItem(.adaptive(minimum: 84))], spacing: 14) {
                            ForEach(glasgramIcons) { icon in
                                Button {
                                    selectedIcon = icon.id
                                } label: {
                                    VStack(spacing: 6) {
                                        RoundedRectangle(cornerRadius: 18, style: .continuous)
                                            .fill(icon.color.gradient)
                                            .frame(width: 68, height: 68)
                                            .overlay(
                                                Image(systemName: icon.group == "Telegram" ? "paperplane.fill" : "person.fill")
                                                    .font(.title2)
                                                    .foregroundStyle(.white)
                                            )
                                            .overlay(
                                                RoundedRectangle(cornerRadius: 18, style: .continuous)
                                                    .stroke(selectedIcon == icon.id ? Color.primary : Color.white.opacity(0.8), lineWidth: selectedIcon == icon.id ? 3 : 1.5)
                                            )
                                        Text(icon.title).font(.caption)
                                    }
                                }
                                .buttonStyle(.plain)
                            }
                        }
                        .padding()
                    }
                    .navigationTitle("Выберите значок")
                }
                .tabItem { Label("Значки", systemImage: "app.grid.fill") }
            }
        }
    }
}
