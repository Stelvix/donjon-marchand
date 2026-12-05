import {createRouter, createWebHistory} from 'vue-router'
import ConnexionForm from '@/components/connexion-form.vue'
import CatalogueVue from '@/components/catalogue-vue.vue'
import CreationObjet from '@/components/creation-objet.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {path: '/', redirect: '/connexion'},
    {path: '/connexion', name:'connexion', component: ConnexionForm},
    {path: '/catalogue', name:'catalogue', component: CatalogueVue},
    {path: '/creation-objet', name:'creation-objet', component: CreationObjet},
  ]
})

export default router
