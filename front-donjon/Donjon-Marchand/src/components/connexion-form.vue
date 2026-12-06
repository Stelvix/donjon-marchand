<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import AppBouton from '@/composable/app-bouton.vue'
import { apiFetch, chargerJetonCsrf } from '@/api/client'

const router = useRouter()

const pseudo = ref('')
const motDePasse = ref('')
const erreur = ref('')

async function seConnecter() {
  erreur.value = ''

  // ferme la session précédente : un échec de connexion ne doit pas laisser l'ancien utilisateur connecté
  await chargerJetonCsrf()
  await apiFetch('/logout', { method: 'POST' })
  sessionStorage.removeItem('pseudo')

  // le jeton CSRF change après la déconnexion
  await chargerJetonCsrf()

  const reponse = await apiFetch('/login', {
    method: 'POST',
    body: new URLSearchParams({ username: pseudo.value, password: motDePasse.value }),
  })

  if (reponse.ok) {
    sessionStorage.setItem('pseudo', pseudo.value)
    router.push('/catalogue')
  } else {
    erreur.value = 'Pseudo ou mot de passe incorrect.'
  }
}
</script>

<template>
  <!--  la page de connexion -->
  <main class="connexion">
    <header class="connexion__hero">
      <h1 class="connexion__title">Bienvenue, aventurier</h1>
      <p class="connexion__intro">
        Connectez-vous pour parcourir les échoppes du donjon et suivre vos commandes.
      </p>
    </header>

    <!--  l'élément est à la fois connexion__card et un bloc panel -->
    <section class="connexion__card panel">
      <h2 class="panel__header">Connexion</h2>

      <form class="connexion__form panel__body" @submit.prevent="seConnecter">
        <div class="field">
          <label class="field__label" for="pseudo">Pseudo</label>
          <input
            id="pseudo"
            v-model="pseudo"
            class="field__input"
            type="text"
            placeholder="Entrez votre pseudo"
            autocomplete="username"
            required
          />
        </div>

        <div class="field">
          <label class="field__label" for="mot-de-passe">Mot de passe</label>
          <input
            id="mot-de-passe"
            v-model="motDePasse"
            class="field__input"
            type="password"
            placeholder="Entrez votre mot de passe"
            autocomplete="current-password"
            required
          />
        </div>

        <p v-if="erreur" class="connexion__erreur" role="alert">{{ erreur }}</p>

        <AppBouton class="connexion__submit" variante="primary" bloc type="submit">
          Se connecter
        </AppBouton>

        <div class="info-row">
          <span class="tag">nouveau</span>
          <span>Pas encore de compte ? <a href="#">Créer un compte</a></span>
        </div>
      </form>
    </section>
  </main>
</template>

<style scoped>
.connexion {
  min-height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2.5rem;
  padding: 4rem 1.25rem;
}

.connexion__hero {
  text-align: center;
  max-width: 38rem;
}

.connexion__title {
  font-size: clamp(2rem, 5vw, 3.25rem);
}

.connexion__intro {
  margin: 1rem 0 0;
  color: var(--text-soft);
  font-size: 1.05rem;
}

.connexion__card {
  width: 100%;
  max-width: 26rem;
}

.connexion__form {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.connexion__submit {
  margin-top: 0.25rem;
}

/* message affiché si la connexion échoue */
.connexion__erreur {
  margin: 0;
  color: var(--copper);
  font-size: 0.95rem;
}

/* un champ de formulaire (libellé + saisie) */
.field {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.field__label {
  display: block;
  font-family: var(--font-label);
  font-size: 0.9rem;
  font-weight: 500;
  letter-spacing: 0.08em;
  color: var(--text-soft);
}

/*  carte sombre en léger dégradé */
.panel {
  background: linear-gradient(180deg, var(--bg-panel-2), var(--bg-panel));
  border: 1px solid var(--border);
  border-radius: var(--radius);
  box-shadow: var(--shadow);
  overflow: hidden;
}

/* Bandeau orange brûlé en tête de panneau */
.panel__header {
  margin: 0;
  padding: 0.85rem 1.5rem;
  background: linear-gradient(180deg, var(--banner), var(--banner-dark));
  border-bottom: 1px solid rgba(0, 0, 0, 0.4);
  color: #fdf1ea;
  font-family: var(--font-title);
  font-size: 1.3rem;
  font-weight: 700;
  letter-spacing: 0.04em;
  text-align: center;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.35);
}

.panel__body {
  padding: 1.75rem 1.5rem;
}

/*  rangée d'information (style fiche) */
.info-row {
  display: flex;
  align-items: center;
  gap: 0.6rem;
  padding: 0.55rem 0.8rem;
  background: var(--bg-row);
  border-radius: 3px;
  font-size: 0.85rem;
  color: var(--text-soft);
}

/* Zone de saisie du champ */
.field__input {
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

.field__input::placeholder {
  color: var(--text-muted);
}

.field__input:focus {
  outline: none;
  border-color: var(--copper-dim);
  box-shadow: 0 0 0 3px rgba(242, 162, 131, 0.15);
}

/* étiquette encadrée (catégorie) */
.tag {
  display: inline-block;
  padding: 0.15rem 0.55rem;
  border: 1px solid var(--copper-dim);
  border-radius: 4px;
  background: rgba(17, 19, 23, 0.7);
  color: var(--copper);
  font-size: 0.75rem;
  font-weight: 500;
}
</style>
