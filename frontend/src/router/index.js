import {createRouter, createWebHistory} from 'vue-router'
import HomeView from '../views/HomeView.vue'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'
import DashboardView from '../views/DashboardView.vue'
import AnalysisView from '../views/AnalysisView.vue'
import ProfileView from '../views/ProfileView.vue'
import AdminDashboardView from "@/views/AdminDashboardView.vue";

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {path: '/login', component: LoginView},
        {path: '/register', component: RegisterView},
        {path: '/profile', component: ProfileView},

        {path: '/', component: HomeView, meta: {requiresUser: true}},
        {path: '/dashboard', component: DashboardView, meta: {requiresUser: true}},
        {path: '/analysis/:id', component: AnalysisView, meta: {requiresUser: true}},

        {path: '/admin', component: AdminDashboardView, meta: {requiresAdmin: true}},
    ],
})
router.beforeEach((to, from, next) => {
    const token = localStorage.getItem('token')
    const role  = localStorage.getItem('role')
    const isAdmin = role === 'ADMIN'

    if (to.meta.requiresUser) {
        if (!token)   return next('/login')
        if (isAdmin)  return next('/admin')
        return next()
    }

    if (to.meta.requiresAdmin) {
        if (!token)  return next('/login')
        if (!isAdmin) return next('/')
        return next()
    }

    if (to.meta.requiresAuth) {
        if (!token) return next('/login')
        return next()
    }

    if ((to.path === '/login' || to.path === '/register') && token) {
        return next(isAdmin ? '/admin' : '/')
    }

    next()
})
export default router
