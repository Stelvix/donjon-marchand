import {createRouter, createWebHistory} from 'vue-router'
import ConnexionForm from '@/components/connexion-form.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {path: '/', redirect: '/connexion'},
    {path: '/connexion', name:'connexion', component: ConnexionForm},
  ]
})

export default router
