<script setup lang="ts">

const props = withDefaults(
  defineProps<{
    variante?: 'primary' | 'secondary'
    type?: 'button' | 'submit' | 'reset'
    bloc?: boolean
    desactive?: boolean
  }>(),
  {
    variante: 'secondary',
    type: 'button',
    bloc: false,
    desactive: false,
  },
)
</script>

<template>
  <button
    class="btn"
    :class="{
      'btn--primary': props.variante === 'primary',
      'btn--block': props.bloc,
    }"
    :type="props.type"
    :disabled="props.desactive"
  >
    <slot />
  </button>
</template>

<style scoped>
.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  padding: 0.75rem 1.5rem;
  background: transparent;
  border: 1px solid var(--border-strong);
  border-radius: var(--radius);
  color: var(--text);
  font-family: var(--font-label);
  font-size: 1rem;
  font-weight: 700;
  letter-spacing: 0.08em;
  cursor: pointer;
  transition: background 0.15s, transform 0.05s;
}

.btn:hover {
  border-color: var(--copper-dim);
}

.btn:active {
  transform: translateY(1px);
}

.btn:focus-visible {
  outline: 2px solid var(--copper);
  outline-offset: 2px;
}

/* bouton principal rouille */
.btn--primary {
  background: var(--rust);
  border-color: transparent;
  color: #fde8dd;
}

.btn--primary:hover {
  background: var(--rust-hover);
  border-color: transparent;
}

/* État désactivé (attribut disabled) */
.btn:disabled {
  opacity: 0.45;
  cursor: not-allowed;
  pointer-events: none;
}

/* bouton pleine largeur */
.btn--block {
  width: 100%;
}
</style>
