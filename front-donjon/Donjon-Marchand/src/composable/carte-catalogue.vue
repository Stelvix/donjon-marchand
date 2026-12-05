<script setup lang="ts">
import { computed } from 'vue'
import type { Objet } from '@/types/objet'
import AppBouton from '@/composable/app-bouton.vue'

const props = defineProps<{
  objet: Objet
}>()

const emit = defineEmits<{
  ajouter: [objet: Objet]
}>()

const enStock = computed(() => props.objet.quantiteStock > 0)

const prixFormate = computed(() =>
  new Intl.NumberFormat('fr-FR', { maximumFractionDigits: 2 }).format(props.objet.prix),
)

const initiale = computed(() => props.objet.nom.charAt(0).toUpperCase())
</script>

<template>
  <article class="carte-catalogue" :class="{ 'carte-catalogue--epuise': !enStock }">
    <div class="carte-catalogue__visuel">
      <slot name="visuel">
        <span class="carte-catalogue__initiale" aria-hidden="true">{{ initiale }}</span>
      </slot>

      <span class="carte-catalogue__tag" :class="{ 'carte-catalogue__tag--epuise': !enStock }">
        {{ enStock ? 'en stock' : 'épuisé' }}
      </span>
    </div>

    <div class="carte-catalogue__corps">
      <h3 class="carte-catalogue__nom">{{ objet.nom }}</h3>
      <p class="carte-catalogue__stock">
        {{ enStock ? `${objet.quantiteStock} en réserve` : 'Plus aucun exemplaire' }}
      </p>
      <p class="carte-catalogue__description">{{ objet.description }}</p>
    </div>

    <footer class="carte-catalogue__pied">
      <span class="carte-catalogue__prix">{{ prixFormate }} <small>drachmes</small></span>
      <AppBouton variante="primary" :desactive="!enStock" @click="emit('ajouter', objet)">
        Ajouter
      </AppBouton>
    </footer>
  </article>
</template>

<style scoped>
/* Bloc CARTE-CATALOGUE */
.carte-catalogue {
  display: flex;
  flex-direction: column;
  background: linear-gradient(180deg, var(--bg-panel-2), var(--bg-panel));
  border: 1px solid var(--border);
  border-radius: var(--radius);
  box-shadow: var(--shadow);
  overflow: hidden;
  transition:
    border-color 0.2s,
    transform 0.2s;
}

.carte-catalogue:hover {
  border-color: var(--copper-dim);
  transform: translateY(-2px);
}

/* Visuel en haut de carte */
.carte-catalogue__visuel {
  position: relative;
  aspect-ratio: 16 / 9;
  display: flex;
  align-items: center;
  justify-content: center;
  background:
    radial-gradient(circle at 50% 70%, rgba(168, 64, 26, 0.45), transparent 65%),
    linear-gradient(180deg, #1a1612, #0f0e0c);
  border-bottom: 1px solid var(--border);
}

.carte-catalogue__visuel :slotted(img) {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.carte-catalogue__initiale {
  font-family: var(--font-title);
  font-size: 3.5rem;
  color: var(--copper);
  opacity: 0.55;
  text-shadow: 0 0 24px rgba(242, 162, 131, 0.35);
}

/* Étiquette de stock (coin haut droit) */
.carte-catalogue__tag {
  position: absolute;
  top: 0.75rem;
  right: 0.75rem;
  padding: 0.15rem 0.55rem;
  border: 1px solid var(--copper-dim);
  border-radius: 4px;
  background: rgba(17, 19, 23, 0.75);
  color: var(--copper);
  font-family: var(--font-label);
  font-size: 0.8rem;
}

.carte-catalogue__tag--epuise {
  border-color: var(--border-strong);
  color: var(--text-muted);
}

/* Contenu */
.carte-catalogue__corps {
  flex: 1;
  padding: 1.25rem 1.25rem 0.5rem;
}

.carte-catalogue__nom {
  font-size: 1.2rem;
  color: var(--text);
}

.carte-catalogue__stock {
  margin: 0.3rem 0 0;
  font-family: var(--font-label);
  font-size: 0.85rem;
  color: var(--text-muted);
}

.carte-catalogue__description {
  margin: 0.75rem 0 0;
  color: var(--text-soft);
  line-height: 1.5;
}

/* Pied : prix + bouton */
.carte-catalogue__pied {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  padding: 1rem 1.25rem 1.25rem;
}

.carte-catalogue__prix {
  font-family: var(--font-title);
  font-size: 1.25rem;
  font-weight: 700;
  color: var(--copper);
}

.carte-catalogue__prix small {
  font-family: var(--font-label);
  font-size: 0.8rem;
  color: var(--text-muted);
}

/*  objet épuisé */
.carte-catalogue--epuise .carte-catalogue__visuel,
.carte-catalogue--epuise .carte-catalogue__nom {
  filter: grayscale(0.7);
  opacity: 0.7;
}
</style>
