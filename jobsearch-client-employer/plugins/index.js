import { initSecurity, hasAuthor, isAuthorized, roles} from './security/index'
import helper from './helper'
import Vue from 'vue'

const plugin = {
  install () {
    Vue.prototype.$helper = helper
    Vue.prototype.$hasAuthor = hasAuthor
    Vue.prototype.$isAuthorized = isAuthorized
    Vue.prototype.$authRoles = roles()
  }
}
Vue.use(plugin)

export default function({app, isDev, isServer}) {
  initSecurity(app.router);
}
