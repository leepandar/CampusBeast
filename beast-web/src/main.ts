import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import 'vant/lib/index.css'
import App from './App.vue'
import router from './router'
import './style.css'

const app = createApp(App)
app.use(createPinia())
app.use(router)
app.use(ElementPlus)

// Vant 按需注册
import { Button, Cell, CellGroup, Empty, NavBar, Tab, Tabs, Tag, Field, Icon, Image as VanImage, Grid, GridItem, Dialog, Toast } from 'vant'
const vantComponents = [Button, Cell, CellGroup, Empty, NavBar, Tab, Tabs, Tag, Field, Icon, VanImage, Grid, GridItem, Dialog, Toast]
vantComponents.forEach(c => app.use(c))

app.mount('#app')
