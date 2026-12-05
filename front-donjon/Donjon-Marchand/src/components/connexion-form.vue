<script setup lang="ts"></script>

<template>
  <main class="connexion-page">
    <header class="hero">
      <h1>Bienvenue, aventurier</h1>
      <p class="intro">
        Connectez-vous pour parcourir les échoppes du donjon et suivre vos commandes.
      </p>
    </header>

    <section class="panel connexion-card">
      <h2 class="panel-header">Connexion</h2>

      <form class="panel-body connexion-form" action="" method="post">
        <div class="champ">
          <label class="label" for="pseudo">Pseudo</label>
          <input
            id="pseudo"
            class="input"
            type="text"
            placeholder="Entrez votre pseudo"
            autocomplete="username"
            required
          />
        </div>


        <div class="champ">
          <label class="label" for="mot-de-passe">Mot de passe</label>
          <input
            id="mot-de-passe"
            class="input"
            type="password"
            placeholder="Entrez votre mot de passe"
            autocomplete="current-password"
            required
          />
        </div>

        <button class="btn-primary" type="submit">Se connecter</button>

        <div class="info-row">
          <span class="tag">nouveau</span>
          <span>Pas encore de compte ? <a href="#">Créer un compte</a></span>
        </div>
      </form>
    </section>
  </main>
</template>

<style scoped>
.connexion-page {
  min-height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2.5rem;
  padding: 4rem 1.25rem;
}

.hero {
  text-align: center;
  max-width: 38rem;
}

.hero h1 {
  font-size: clamp(2rem, 5vw, 3.25rem);
}

.intro {
  margin: 1rem 0 0;
  color: var(--text-soft);
  font-size: 1.05rem;
}

.connexion-card {
  width: 100%;
  max-width: 26rem;
}

.connexion-form {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.champ {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.btn-primary {
  width: 100%;
  margin-top: 0.25rem;
}
</style>
