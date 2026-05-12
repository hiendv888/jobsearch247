module.exports = {
  /*
  ** Headers of the page
  */
  mode: 'spa',
  head: {
    title: 'Job Search - công cụ lọc tin ứng tuyển việc làm dành cho nhà tuyển dụng',
    meta: [
      { charset: 'utf-8' },
      { name: 'viewport', content: 'width=device-width, initial-scale=1' },
      { hid: 'description', name: 'description', content: 'Nuxt.js project' }
    ],
    link: [
      { rel: 'icon', type: 'image/x-icon', href: '/favicon.ico' }
    ]
  },
  // auth: {
  //   localStorage: true,
  //   // cookie: {
  //   //   options: {
  //   //     expires: 7
  //   //   }
  // },
  plugins: ['@/plugins/index'],
  // serverMiddleware: ['@/middleware/index'],
  router: {
    base:  process.env.NODE_ENV === 'development' ? '/job-search' : '/',
    // scrollBehavior() {
    //   document.getElementById('__nuxt').scrollIntoView();
    // }
  },
  /*
  ** Customize the progress bar color
  */
  // loading: { color: '#3B8070' },
  publicPath: process.env.NODE_ENV === 'development' ? '/job-search' : '/',
  /*
  ** Build configuration
  */
  build: {
    /*
    ** Run ESLint on save
    */
    extend (config, { isDev, isClient, publicPath }) {
      if (isDev) {
        process.env['API_ENDPOINT'] = 'http://localhost:9999';
        config.module.rules.push({
          enforce: 'pre',
          test: /\.(js|vue)$/,
          loader: 'eslint-loader',
          exclude: /(node_modules)/
        })
      } else {
        process.env['API_ENDPOINT'] = 'http://10.10.11.176:9999';
      }
    }
  }
}

