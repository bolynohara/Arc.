package com.example.features.tools

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LiquidGlassBadge
import com.example.ui.theme.LiquidGlassCard

enum class DnsCategory(val label: String, val icon: ImageVector, val accent: Color) {
    UMUM("Umum", Icons.Rounded.Speed, Color(0xFF0284C7)),
    ADBLOCK("AdBlock", Icons.Rounded.Block, Color(0xFF10B981)),
    KELUARGA("Keluarga", Icons.Rounded.FamilyRestroom, Color(0xFFEC4899)),
    KEAMANAN("Keamanan", Icons.Rounded.Security, Color(0xFFF59E0B))
}

data class DnsProvider(
    val id: String,
    val name: String,
    val category: DnsCategory,
    val description: String,
    val primaryIpv4: String,
    val secondaryIpv4: String,
    val primaryIpv6: String,
    val dotHostname: String,
    val dohUrl: String
)

private val DNS_PROVIDERS: List<DnsProvider> = listOf(
    DnsProvider(
        id = "cloudflare",
        name = "Cloudflare DNS",
        category = DnsCategory.UMUM,
        description = "Sangat cepat, ringan, dan fokus privasi tanpa menjual data.",
        primaryIpv4 = "1.1.1.1",
        secondaryIpv4 = "1.0.0.1",
        primaryIpv6 = "2606:4700:4700::1111",
        dotHostname = "one.one.one.one",
        dohUrl = "https://cloudflare-dns.com/dns-query"
    ),
    DnsProvider(
        id = "google",
        name = "Google Public DNS",
        category = DnsCategory.UMUM,
        description = "Stabil secara global dan cocok untuk hampir semua jaringan.",
        primaryIpv4 = "8.8.8.8",
        secondaryIpv4 = "8.8.4.4",
        primaryIpv6 = "2001:4860:4860::8888",
        dotHostname = "dns.google",
        dohUrl = "https://dns.google/dns-query"
    ),
    DnsProvider(
        id = "opendns",
        name = "OpenDNS Home",
        category = DnsCategory.UMUM,
        description = "DNS andal dari Cisco dengan proteksi phishing dasar.",
        primaryIpv4 = "208.67.222.222",
        secondaryIpv4 = "208.67.220.220",
        primaryIpv6 = "2620:119:35::35",
        dotHostname = "dns.opendns.com",
        dohUrl = "https://doh.opendns.com/dns-query"
    ),
    DnsProvider(
        id = "dns_sb",
        name = "DNS.SB",
        category = DnsCategory.UMUM,
        description = "DNS publik fokus privasi tanpa pencatatan log.",
        primaryIpv4 = "185.222.222.222",
        secondaryIpv4 = "45.11.45.11",
        primaryIpv6 = "2a09::",
        dotHostname = "dot.sb",
        dohUrl = "https://doh.sb/dns-query"
    ),
    DnsProvider(
        id = "adguard",
        name = "AdGuard DNS",
        category = DnsCategory.ADBLOCK,
        description = "Memblokir iklan, pelacak (tracker), dan domain berbahaya.",
        primaryIpv4 = "94.140.14.14",
        secondaryIpv4 = "94.140.15.15",
        primaryIpv6 = "2a10:50c0::ad1:ff",
        dotHostname = "dns.adguard-dns.com",
        dohUrl = "https://dns.adguard-dns.com/dns-query"
    ),
    DnsProvider(
        id = "controld_ads",
        name = "Control D (Ads & Tracker)",
        category = DnsCategory.ADBLOCK,
        description = "Memblokir iklan, tracker, dan malware secara gratis.",
        primaryIpv4 = "76.76.2.2",
        secondaryIpv4 = "76.76.10.2",
        primaryIpv6 = "2606:1a40::2",
        dotHostname = "p2.freedns.controld.com",
        dohUrl = "https://freedns.controld.com/p2"
    ),
    DnsProvider(
        id = "mullvad_adblock",
        name = "Mullvad AdBlock DNS",
        category = DnsCategory.ADBLOCK,
        description = "DNS tanpa log dengan blokir iklan & tracker dari Mullvad.",
        primaryIpv4 = "194.242.2.3",
        secondaryIpv4 = "194.242.2.2",
        primaryIpv6 = "2a07:e340::3",
        dotHostname = "adblock.dns.mullvad.net",
        dohUrl = "https://adblock.dns.mullvad.net/dns-query"
    ),
    DnsProvider(
        id = "nextdns",
        name = "NextDNS (Umum)",
        category = DnsCategory.ADBLOCK,
        description = "Resolver cepat; gunakan ID pribadi di nextdns.io untuk filter kustom.",
        primaryIpv4 = "45.90.28.0",
        secondaryIpv4 = "45.90.30.0",
        primaryIpv6 = "2a07:a8c0::",
        dotHostname = "dns.nextdns.io",
        dohUrl = "https://dns.nextdns.io"
    ),
    DnsProvider(
        id = "adguard_unfiltered",
        name = "AdGuard Unfiltered",
        category = DnsCategory.ADBLOCK,
        description = "Enkripsi penuh DNS tanpa penyaringan iklan atau konten.",
        primaryIpv4 = "94.140.14.140",
        secondaryIpv4 = "94.140.14.141",
        primaryIpv6 = "2a10:50c0::1:ff",
        dotHostname = "unfiltered.adguard-dns.com",
        dohUrl = "https://unfiltered.adguard-dns.com/dns-query"
    ),
    DnsProvider(
        id = "cloudflare_family",
        name = "Cloudflare for Families",
        category = DnsCategory.KELUARGA,
        description = "Memblokir malware serta konten dewasa secara otomatis.",
        primaryIpv4 = "1.1.1.3",
        secondaryIpv4 = "1.0.0.3",
        primaryIpv6 = "2606:4700:4700::1113",
        dotHostname = "family.cloudflare-dns.com",
        dohUrl = "https://family.cloudflare-dns.com/dns-query"
    ),
    DnsProvider(
        id = "adguard_family",
        name = "AdGuard Family",
        category = DnsCategory.KELUARGA,
        description = "Blokir iklan, tracker, konten dewasa, serta aktifkan SafeSearch.",
        primaryIpv4 = "94.140.14.15",
        secondaryIpv4 = "94.140.15.16",
        primaryIpv6 = "2a10:50c0::bad1:ff",
        dotHostname = "family.adguard-dns.com",
        dohUrl = "https://family.adguard-dns.com/dns-query"
    ),
    DnsProvider(
        id = "opendns_family",
        name = "OpenDNS FamilyShield",
        category = DnsCategory.KELUARGA,
        description = "Memblokir situs dewasa dan berbahaya untuk perangkat keluarga.",
        primaryIpv4 = "208.67.222.123",
        secondaryIpv4 = "208.67.220.123",
        primaryIpv6 = "2620:119:35::123",
        dotHostname = "familyshield.opendns.com",
        dohUrl = "https://doh.familyshield.opendns.com/dns-query"
    ),
    DnsProvider(
        id = "cleanbrowsing_family",
        name = "CleanBrowsing Family",
        category = DnsCategory.KELUARGA,
        description = "Ramah anak dengan blokir konten dewasa, proxy/VPN, dan SafeSearch.",
        primaryIpv4 = "185.228.168.168",
        secondaryIpv4 = "185.228.169.168",
        primaryIpv6 = "2a0d:2a00:1::",
        dotHostname = "family-filter-dns.cleanbrowsing.org",
        dohUrl = "https://doh.cleanbrowsing.org/doh/family-filter/"
    ),
    DnsProvider(
        id = "quad9",
        name = "Quad9 Secured",
        category = DnsCategory.KEAMANAN,
        description = "Blokir domain malware & phishing menggunakan intelijen ancaman global.",
        primaryIpv4 = "9.9.9.9",
        secondaryIpv4 = "149.112.112.112",
        primaryIpv6 = "2620:fe::fe",
        dotHostname = "dns.quad9.net",
        dohUrl = "https://dns.quad9.net/dns-query"
    ),
    DnsProvider(
        id = "cloudflare_malware",
        name = "Cloudflare Security",
        category = DnsCategory.KEAMANAN,
        description = "Cepat seperti 1.1.1.1 namun memblokir situs malware & phishing.",
        primaryIpv4 = "1.1.1.2",
        secondaryIpv4 = "1.0.0.2",
        primaryIpv6 = "2606:4700:4700::1112",
        dotHostname = "security.cloudflare-dns.com",
        dohUrl = "https://security.cloudflare-dns.com/dns-query"
    ),
    DnsProvider(
        id = "cleanbrowsing_security",
        name = "CleanBrowsing Security",
        category = DnsCategory.KEAMANAN,
        description = "Memblokir domain malware, phishing, dan spam.",
        primaryIpv4 = "185.228.168.9",
        secondaryIpv4 = "185.228.169.9",
        primaryIpv6 = "2a0d:2a00:1::2",
        dotHostname = "security-filter-dns.cleanbrowsing.org",
        dohUrl = "https://doh.cleanbrowsing.org/doh/security-filter/"
    ),
    DnsProvider(
        id = "controld_malware",
        name = "Control D (Malware)",
        category = DnsCategory.KEAMANAN,
        description = "Fokus memblokir domain malware dan phishing berbahaya.",
        primaryIpv4 = "76.76.2.1",
        secondaryIpv4 = "76.76.10.1",
        primaryIpv6 = "2606:1a40::1",
        dotHostname = "p1.freedns.controld.com",
        dohUrl = "https://freedns.controld.com/p1"
    )
)

private fun copyDnsValue(context: Context, label: String, value: String) {
    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cb.setPrimaryClip(ClipData.newPlainText(label, value))
    Toast.makeText(context, "Disalin: $value", Toast.LENGTH_SHORT).show()
}

@Composable
fun DnsDirectoryTab(bottomPadding: Dp) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<DnsCategory?>(null) }

    val filtered = remember(query, selectedCategory) {
        val q = query.trim().lowercase()
        DNS_PROVIDERS.filter { provider ->
            val catOk = selectedCategory == null || provider.category == selectedCategory
            val qOk = q.isBlank() ||
                provider.name.lowercase().contains(q) ||
                provider.description.lowercase().contains(q) ||
                provider.primaryIpv4.contains(q) ||
                provider.dotHostname.lowercase().contains(q)
            catOk && qOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = cs.primary, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Cara Pasang DNS Pribadi (Android)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurface
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Buka Pengaturan HP → Koneksi / Jaringan → DNS Pribadi → Nama host penyedia DNS pribadi, lalu tempel alamat DoT di bawah.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                placeholder = { Text("Cari DNS (mis. AdGuard, 1.1.1.1, Family)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dns_search_input")
            )
        }

        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("Semua (${DNS_PROVIDERS.size})") },
                        modifier = Modifier.testTag("dns_cat_all")
                    )
                }
                items(DnsCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        leadingIcon = {
                            Icon(cat.icon, contentDescription = null, tint = cat.accent, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(cat.label, maxLines = 1) },
                        modifier = Modifier.testTag("dns_cat_${cat.name.lowercase()}")
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { dns ->
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dns_card_${dns.id}"),
                padding = 14.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(dns.category.accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = dns.category.icon,
                            contentDescription = dns.category.label,
                            tint = dns.category.accent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = dns.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurface
                        )
                        Text(
                            text = dns.description,
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    LiquidGlassBadge(text = dns.category.label, color = dns.category.accent)
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.28f))
                Spacer(Modifier.height(6.dp))

                DnsCopyRow(
                    label = "Private DNS (DoT)",
                    value = dns.dotHostname,
                    highlight = true,
                    onCopy = { copyDnsValue(context, "${dns.name} DoT", dns.dotHostname) }
                )
                DnsCopyRow(
                    label = "IPv4 Utama",
                    value = dns.primaryIpv4,
                    onCopy = { copyDnsValue(context, "${dns.name} IPv4 Utama", dns.primaryIpv4) }
                )
                DnsCopyRow(
                    label = "IPv4 Cadangan",
                    value = dns.secondaryIpv4,
                    onCopy = { copyDnsValue(context, "${dns.name} IPv4 Cadangan", dns.secondaryIpv4) }
                )
                DnsCopyRow(
                    label = "IPv6",
                    value = dns.primaryIpv6,
                    onCopy = { copyDnsValue(context, "${dns.name} IPv6", dns.primaryIpv6) }
                )
                DnsCopyRow(
                    label = "DoH URL",
                    value = dns.dohUrl,
                    onCopy = { copyDnsValue(context, "${dns.name} DoH", dns.dohUrl) }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = {
                            val summary = buildString {
                                appendLine(dns.name)
                                appendLine("Private DNS (DoT): ${dns.dotHostname}")
                                appendLine("IPv4: ${dns.primaryIpv4} / ${dns.secondaryIpv4}")
                                appendLine("IPv6: ${dns.primaryIpv6}")
                                append("DoH: ${dns.dohUrl}")
                            }
                            copyDnsValue(context, dns.name, summary)
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Salin Semua")
                    }
                }
            }
        }
    }
}

@Composable
private fun DnsCopyRow(
    label: String,
    value: String,
    highlight: Boolean = false,
    onCopy: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (highlight) cs.primary.copy(alpha = 0.08f) else Color.Transparent)
            .clickable(onClick = onCopy)
            .padding(start = 8.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (highlight) cs.primary else cs.onSurfaceVariant
            )
            Text(
                text = value,
                fontFamily = InterFontFamily,
                fontWeight = if (highlight) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 13.sp,
                color = cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onCopy) {
            Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = "Salin $label",
                tint = cs.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
