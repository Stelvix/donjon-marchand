<script setup lang="ts">
import { ref } from 'vue'
import type { Objet } from '@/types/objet'
import CarteCatalogue from '@/composable/carte-catalogue.vue'

// TODO : remplacer par l'appel API quand l'endpoint des objets existera côté back
const objets = ref<Objet[]>([
  {
    id: 1,
    nom: 'Épée longue',
    description: 'Lame d’acier forgée à la main, équilibrée pour le combat à une ou deux mains.',
    quantiteStock: 4,
    prix: 15,
  },
  {
    id: 2,
    nom: 'Potion de soins',
    description: 'Un liquide rouge qui pétille. Referme les plaies en quelques secondes.',
    quantiteStock: 12,
    prix: 50,
  },
  {
    id: 3,
    nom: 'Corde en chanvre',
    description: 'Quinze mètres de corde solide. L’indispensable de tout aventurier.',
    quantiteStock: 0,
    prix: 1,
  },
  {
    id: 4,
    nom: 'Bouclier de chêne',
    description: 'Bois cerclé de fer, assez robuste pour encaisser la charge d’un ogre.',
    quantiteStock: 0,
    prix: 10,
  },
  {
    id: 5,
    nom: 'Parchemin de lumière',
    description: 'Un sort simple qui illumine les couloirs les plus sombres du donjon.',
    quantiteStock: 3,
    prix: 25,
  },
  {
    id: 6,
    nom: 'Lanterne à capote',
    description: 'Éclaire sur dix mètres. Le volet permet de masquer sa lueur en un geste.',
    quantiteStock: 7,
    prix: 5,
  },
])

function ajouterAuPanier(objet: Objet) {
  // TODO : la création d'une ligne de commande
  console.log('Ajouté au panier :', objet.nom)
}
</script>

<template>
  <!-- la page catalogue -->
  <main class="catalogue">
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
        <span class="catalogue__compteur">{{ objets.length }} objets</span>
      </div>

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

.catalogue__compteur {
  font-family: var(--font-label);
  font-size: 0.9rem;
  color: var(--text-muted);
}

/* Grille de cartes : s'adapte à la largeur de l'écran */
.catalogue__grille {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(18rem, 1fr));
  gap: 1.75rem;
}
</style>
