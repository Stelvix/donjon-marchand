<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import type { Objet } from '@/types/objet'
import CarteCatalogue from '@/composable/carte-catalogue.vue'
import AppBouton from '@/composable/app-bouton.vue'
import { apiFetch } from '@/api/client'

const router = useRouter()

const objets = ref<Objet[]>([])
const erreur = ref('')
const chargement = ref(true)
const pseudo = sessionStorage.getItem('pseudo')

// Au chargement de la page on récupère les objets
onMounted(async () => {
  const reponse = await apiFetch('/api/objets')
  chargement.value = false

  // Si pas connecté, on renvoie vers la page de connexion
  if (reponse.status === 401) {
    router.push('/connexion')
    return
  }

  if (!reponse.ok) {
    erreur.value = 'Impossible de charger le catalogue.'
    return
  }

  objets.value = await reponse.json()
})

// Déconnexion : POST /logout (apiFetch ajoute le jeton CSRF) puis retour à la connexion
async function seDeconnecter() {
  await apiFetch('/logout', { method: 'POST' })
  sessionStorage.removeItem('pseudo')
  router.push('/connexion')
}

function ajouterAuPanier(objet: Objet) {
  // TODO : la création d'une ligne de commande
  console.log('Ajouté au panier :', objet.nom)
}
</script>

<template>
  <!-- la page catalogue -->
  <main class="catalogue">
    <div class="catalogue__barre">
      <span v-if="pseudo" class="catalogue__utilisateur">
        Connecté en tant que <strong>{{ pseudo }}</strong>
      </span>
      <AppBouton @click="seDeconnecter">Se déconnecter</AppBouton>
    </div>

    <header class="catalogue__hero">
      <h1 class="catalogue__title">L’échoppe du donjon</h1>
      <p class="catalogue__intro">
        Armes, potions et équipement d’aventurier : tout ce qu’il faut pour survivre aux
        profondeurs.
      </p>
    </header>

    <section class="catalogue__section">
      <div class="catalogue__entete">
        <h2 class="catalogue__sous-titre">Marchandises</h2>
        <div class="catalogue__outils">
          <span class="catalogue__compteur">{{ objets.length }} objets</span>
          <AppBouton variante="primary" @click="router.push('/creation-objet')">
            Créer un objet
          </AppBouton>
        </div>
      </div>

      <p v-if="chargement" class="catalogue__message">Chargement du catalogue…</p>
      <p v-else-if="erreur" class="catalogue__message" role="alert">{{ erreur }}</p>
      <p v-else-if="objets.length === 0" class="catalogue__message">
        Aucun objet dans l’échoppe pour le moment.
      </p>

      <div class="catalogue__grille">
        <CarteCatalogue
          v-for="objet in objets"
          :key="objet.id"
          :objet="objet"
          @ajouter="ajouterAuPanier"
        />
      </div>
    </section>
  </main>
</template>

<style scoped>
/* Bloc CATALOGUE */
.catalogue {
  max-width: 72rem;
  margin: 0 auto;
  padding: 4rem 1.25rem;
}

/* barre du haut avec le bouton de déconnexion */
.catalogue__barre {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 1rem;
  margin-bottom: 2rem;
}

.catalogue__utilisateur {
  color: var(--text-soft);
  font-size: 0.95rem;
}

.catalogue__hero {
  max-width: 40rem;
  margin: 0 auto 4rem;
  text-align: center;
}

.catalogue__title {
  font-size: clamp(2rem, 5vw, 3.25rem);
}

.catalogue__intro {
  margin: 1rem 0 0;
  color: var(--text-soft);
  font-size: 1.05rem;
}

/* En-tête de section : titre à gauche, compteur à droite */
.catalogue__entete {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 1rem;
  padding-bottom: 0.75rem;
  margin-bottom: 1.75rem;
  border-bottom: 1px solid var(--border);
}

.catalogue__sous-titre {
  font-size: 1.75rem;
}

.catalogue__outils {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.catalogue__compteur {
  font-family: var(--font-label);
  font-size: 0.9rem;
  color: var(--text-muted);
}

/* message si erreur ou catalogue vide */
.catalogue__message {
  color: var(--text-soft);
}

/* Grille de cartes : s'adapte à la largeur de l'écran */
.catalogue__grille {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(18rem, 1fr));
  gap: 1.75rem;
}
</style>
