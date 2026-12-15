package com.example.weatherapp.ecrans

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.weatherapp.donnees.Profil
import com.example.weatherapp.viewmodel.ProfilViewModel

// Les 4 images à mettre dans res/drawable (soleil.png, nuage.png, pluie.png, neige.png)
val PHOTOS = listOf("soleil", "nuage", "pluie", "neige")

// Affiche l'image dont le nom est donné (ou une icône si elle est introuvable)
@Composable
fun PhotoProfil(photo: String?, taille: Dp) {
    val ctx = LocalContext.current
    val id = ctx.resources.getIdentifier(photo ?: "", "drawable", ctx.packageName)
    if (id != 0) {
        Image(painterResource(id), null, Modifier.size(taille).clip(CircleShape), contentScale = ContentScale.Crop)
    } else {
        Icon(Icons.Default.Person, null, Modifier.size(taille))
    }
}

@Composable
fun ProfilScreen(vm: ProfilViewModel) {
    val profils by vm.profils.collectAsState()
    var profilEnEdition by remember { mutableStateOf<Profil?>(null) } // null = formulaire fermé

    Box(Modifier.fillMaxSize()) {
        // La grille ajoute des colonnes sur tablette
        LazyVerticalGrid(
            columns = GridCells.Adaptive(300.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(profils) { p ->
                CarteProfil(p, onClick = { profilEnEdition = p }, onSupprimer = { vm.supprimer(p) })
            }
        }
        FloatingActionButton(
            onClick = { profilEnEdition = Profil(nom = "", photo = null, roles = "") },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) { Icon(Icons.Default.Add, contentDescription = "Ajouter un profil") }
    }

    profilEnEdition?.let { p ->
        FormulaireProfil(
            profil = p,
            onAnnuler = { profilEnEdition = null },
            onEnregistrer = { vm.sauvegarder(it); profilEnEdition = null }
        )
    }
}

@Composable
fun CarteProfil(p: Profil, onClick: () -> Unit, onSupprimer: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            PhotoProfil(p.photo, 56.dp)
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(p.nom, style = MaterialTheme.typography.titleMedium)
                Text(p.roles)
            }
            IconButton(onSupprimer) { Icon(Icons.Default.Delete, contentDescription = "Supprimer") }
        }
    }
}

@Composable
fun FormulaireProfil(profil: Profil, onAnnuler: () -> Unit, onEnregistrer: (Profil) -> Unit) {
    var nom by remember { mutableStateOf(profil.nom) }
    var roles by remember { mutableStateOf(profil.roles) }
    var photo by remember { mutableStateOf(profil.photo) }

    AlertDialog(
        onDismissRequest = onAnnuler,
        title = { Text(if (profil.id == 0) "Nouveau profil" else "Modifier le profil") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Photo")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PHOTOS.forEach { nomPhoto ->
                        val couleur = if (nomPhoto == photo) MaterialTheme.colorScheme.primary else Color.Transparent
                        Box(Modifier.border(3.dp, couleur, CircleShape).clickable { photo = nomPhoto }) {
                            PhotoProfil(nomPhoto, 48.dp)
                        }
                    }
                }
                OutlinedTextField(nom, { nom = it }, label = { Text("Nom") })
                OutlinedTextField(roles, { roles = it }, label = { Text("Rôles (séparés par des virgules)") })
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onEnregistrer(profil.copy(nom = nom.trim(), roles = roles.trim(), photo = photo)) },
                enabled = nom.isNotBlank()
            ) { Text("Enregistrer") }
        },
        dismissButton = { TextButton(onAnnuler) { Text("Annuler") } }
    )
}
