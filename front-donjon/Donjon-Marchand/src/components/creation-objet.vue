<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import type { Objet } from '@/types/objet'
import AppBouton from '@/composable/app-bouton.vue'
import CarteCatalogue from '@/composable/carte-catalogue.vue'
import { apiFetch, chargerJetonCsrf } from '@/api/client'

const router = useRouter()

// Miroir de CreationObjetDto côté back : un Objet sans id
type CreationObjet = Omit<Objet, 'id'>

const valeursInitiales = (): CreationObjet => ({
  nom: '',
  description: '',
  quantiteStock: 0,
  prix: 0,
})

const formulaire = reactive<CreationObjet>(valeursInitiales())
const messageSucces = ref('')
// message d'erreur renvoyé par l'API (ou erreur réseau)
const messageErreur = ref('')
// évite les doubles envois pendant l'appel au back
const envoiEnCours = ref(false)

// Aperçu en direct : la carte telle qu'elle apparaîtra dans le catalogue
const apercu = computed<Objet>(() => ({
  id: 0,
  nom: formulaire.nom.trim() || 'Nom de l’objet',
  description: formulaire.description.trim() || 'La description apparaîtra ici.',
  quantiteStock: formulaire.quantiteStock,
  prix: formulaire.prix,
}))

const erreurs = computed(() => ({
  nom: formulaire.nom.trim() === '' ? 'Le nom est obligatoire.' : '',
  prix:
    typeof formulaire.prix !== 'number' || Number.isNaN(formulaire.prix)
      ? 'Le prix est obligatoire.'
      : formulaire.prix < 0
        ? 'Le prix ne peut pas être négatif.'
        : '',
  quantiteStock:
    !Number.isInteger(formulaire.quantiteStock) || formulaire.quantiteStock < 0
      ? 'Le stock doit être un nombre entier positif.'
      : '',
}))

const formulaireValide = computed(() => Object.values(erreurs.value).every((e) => e === ''))

// Lit le message d'erreur renvoyé par l'API ({ message: ... }), sinon un message par défaut
async function lireMessageErreur(reponse: Response, parDefaut: string): Promise<string> {
  try {
    const corps = await reponse.json()
    return corps?.message || parDefaut
  } catch {
    // corps vide ou pas du JSON
    return parDefaut
  }
}

async function creerObjet() {
  if (!formulaireValide.value || envoiEnCours.value) return

  messageSucces.value = ''
  messageErreur.value = ''
  envoiEnCours.value = true

  try {
    // on s'assure d'avoir un jeton CSRF à jour avant le POST
    await chargerJetonCsrf()

    // POST /api/objets : apiFetch ajoute le cookie de session et l'en-tête X-XSRF-TOKEN
    const reponse = await apiFetch('/api/objets', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        nom: formulaire.nom.trim(),
        description: formulaire.description.trim(),
        prix: formulaire.prix,
        quantiteStock: formulaire.quantiteStock,
      }),
    })

    if (reponse.ok) {
      const objetCree: Objet = await reponse.json()
      messageSucces.value = `« ${objetCree.nom} » a été ajouté à l’échoppe.`
      reinitialiser(false)
    } else if (reponse.status === 401) {
      // session absente ou expirée : on renvoie vers la connexion
      messageErreur.value = 'Votre session a expiré, veuillez vous reconnecter.'
      router.push('/connexion')
    } else if (reponse.status === 403) {
      messageErreur.value = 'Action refusée : vous n’avez pas les droits pour créer un objet.'
    } else if (reponse.status === 400) {
      // requête invalide : on affiche le message renvoyé par l'API
      messageErreur.value = await lireMessageErreur(reponse, 'Les informations saisies sont invalides.')
    } else {
      messageErreur.value = await lireMessageErreur(
        reponse,
        'Une erreur est survenue côté serveur, réessayez plus tard.',
      )
    }
  } catch {
    // fetch échoue seulement si le serveur est injoignable (back arrêté, réseau...)
    messageErreur.value = 'Impossible de contacter le serveur. Vérifiez que l’API est démarrée.'
  } finally {
    envoiEnCours.value = false
  }
}

function reinitialiser(effacerMessage = true) {
  Object.assign(formulaire, valeursInitiales())
  if (effacerMessage) {
    messageSucces.value = ''
    messageErreur.value = ''
  }
}
</script>

<template>
  <!-- Bloc CREATION-OBJET : la page de création d'un objet -->
  <main class="creation-objet">
    <header class="creation-objet__hero">
      <h1 class="creation-objet__title">Forger un nouvel objet</h1>
      <p class="creation-objet__intro">
        Ajoutez une marchandise à l’échoppe. L’aperçu montre la carte telle qu’elle apparaîtra
        dans le catalogue.
      </p>
      <AppBouton class="creation-objet__retour" @click="router.push('/catalogue')">
        Mon catalogue
      </AppBouton>
    </header>

    <div class="creation-objet__contenu">
      <!-- Formulaire -->
      <section class="creation-objet__panel">
        <h2 class="creation-objet__bandeau">Nouvel objet</h2>

        <form class="creation-objet__form" novalidate @submit.prevent="creerObjet">
          <p v-if="messageSucces" class="creation-objet__succes" role="status">
            {{ messageSucces }}
          </p>
          <p v-if="messageErreur" class="creation-objet__erreur" role="alert">
            {{ messageErreur }}
          </p>

          <div class="champ">
            <label class="champ__label" for="nom">Nom</label>
            <input
              id="nom"
              v-model="formulaire.nom"
              class="champ__input"
              :class="{ 'champ__input--erreur': erreurs.nom && formulaire.nom !== '' }"
              type="text"
              placeholder="Ex : Épée longue"
              maxlength="100"
              required
            />
          </div>

          <div class="champ">
            <label class="champ__label" for="description">Description</label>
            <textarea
              id="description"
              v-model="formulaire.description"
              class="champ__input champ__input--zone"
              placeholder="Décrivez l’objet en une ou deux phrases"
              rows="4"
              maxlength="255"
            ></textarea>
          </div>

          <div class="creation-objet__ligne">
            <div class="champ">
              <label class="champ__label" for="prix">Prix (po)</label>
              <input
                id="prix"
                v-model.number="formulaire.prix"
                class="champ__input"
                :class="{ 'champ__input--erreur': erreurs.prix }"
                type="number"
                min="0"
                step="0.01"
              />
              <span v-if="erreurs.prix" class="champ__erreur">{{ erreurs.prix }}</span>
            </div>

            <div class="champ">
              <label class="champ__label" for="stock">Quantité en stock</label>
              <input
                id="stock"
                v-model.number="formulaire.quantiteStock"
                class="champ__input"
                :class="{ 'champ__input--erreur': erreurs.quantiteStock }"
                type="number"
                min="0"
                step="1"
              />
              <span v-if="erreurs.quantiteStock" class="champ__erreur">
                {{ erreurs.quantiteStock }}
              </span>
            </div>
          </div>

          <div class="creation-objet__actions">
            <AppBouton type="button" @click="reinitialiser()">Réinitialiser</AppBouton>
            <AppBouton
              variante="primary"
              type="submit"
              :desactive="!formulaireValide || envoiEnCours"
            >
              {{ envoiEnCours ? 'Création…' : 'Créer l’objet' }}
            </AppBouton>
          </div>
        </form>
      </section>

      <!-- Aperçu -->
      <aside class="creation-objet__apercu">
        <span class="creation-objet__apercu-label">Aperçu</span>
        <CarteCatalogue :objet="apercu" />
      </aside>
    </div>
  </main>
</template>

<style scoped>
/* Bloc CREATION-OBJET */
.creation-objet {
  max-width: 64rem;
  margin: 0 auto;
  padding: 4rem 1.25rem;
}

.creation-objet__hero {
  max-width: 40rem;
  margin: 0 auto 3rem;
  text-align: center;
}

.creation-objet__title {
  font-size: clamp(2rem, 5vw, 3rem);
}

.creation-objet__intro {
  margin: 1rem 0 0;
  color: var(--text-soft);
  font-size: 1.05rem;
}

.creation-objet__retour {
  margin-top: 1.5rem;
}

/* Formulaire à gauche, aperçu à droite (empilés sur mobile) */
.creation-objet__contenu {
  display: grid;
  grid-template-columns: minmax(0, 3fr) minmax(0, 2fr);
  gap: 2rem;
  align-items: start;
}

@media (max-width: 760px) {
  .creation-objet__contenu {
    grid-template-columns: 1fr;
  }
}

/* Panneau du formulaire */
.creation-objet__panel {
  background: linear-gradient(180deg, var(--bg-panel-2), var(--bg-panel));
  border: 1px solid var(--border);
  border-radius: var(--radius);
  box-shadow: var(--shadow);
  overflow: hidden;
}

.creation-objet__bandeau {
  margin: 0;
  padding: 0.85rem 1.5rem;
  background: linear-gradient(180deg, var(--banner), var(--banner-dark));
  border-bottom: 1px solid rgba(0, 0, 0, 0.4);
  color: #fdf1ea;
  font-size: 1.3rem;
  font-weight: 700;
  letter-spacing: 0.04em;
  text-align: center;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.35);
}

.creation-objet__form {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
  padding: 1.75rem 1.5rem;
}

.creation-objet__ligne {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.creation-objet__actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
  margin-top: 0.5rem;
}

.creation-objet__succes {
  margin: 0;
  padding: 0.65rem 0.9rem;
  border: 1px solid #3f6b3a;
  border-radius: var(--radius);
  background: rgba(63, 107, 58, 0.15);
  color: #b6dba9;
  font-size: 0.95rem;
}

/* Message d'erreur renvoyé par l'API */
.creation-objet__erreur {
  margin: 0;
  padding: 0.65rem 0.9rem;
  border: 1px solid #b4452f;
  border-radius: var(--radius);
  background: rgba(180, 69, 47, 0.15);
  color: #e08a76;
  font-size: 0.95rem;
}

/* Aperçu : reste visible en scrollant */
.creation-objet__apercu {
  position: sticky;
  top: 2rem;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.creation-objet__apercu-label {
  font-family: var(--font-label);
  font-size: 0.9rem;
  letter-spacing: 0.08em;
  color: var(--text-muted);
}

/* ---------- Bloc CHAMP : un champ de formulaire ---------- */
.champ {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.champ__label {
  font-family: var(--font-label);
  font-size: 0.9rem;
  font-weight: 500;
  letter-spacing: 0.08em;
  color: var(--text-soft);
}

.champ__input {
  width: 100%;
  padding: 0.8rem 1rem;
  background: var(--bg-input);
  border: 1px solid var(--border-strong);
  border-radius: var(--radius);
  color: var(--text);
  font-family: var(--font-body);
  font-size: 0.95rem;
  transition: border-color 0.15s, box-shadow 0.15s;
}

.champ__input::placeholder {
  color: var(--text-muted);
}

.champ__input:focus {
  outline: none;
  border-color: var(--copper-dim);
  box-shadow: 0 0 0 3px rgba(242, 162, 131, 0.15);
}

.champ__input--zone {
  resize: vertical;
  min-height: 6rem;
  line-height: 1.5;
}

.champ__input--erreur {
  border-color: #b4452f;
}

.champ__erreur {
  font-size: 0.85rem;
  color: #e08a76;
}
</style>
