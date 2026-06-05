module.exports = {
  lintOnSave: false,
  devServer: {
    port: 8084,
    proxy: {
      '/api': {
        target: 'http://127.0.0.1:8085',
        changeOrigin: true,
        pathRewrite: {
          '^/api': '/api'
        }
      },
      '/upload': {
        target: 'http://127.0.0.1:8085',
        changeOrigin: true,
        pathRewrite: {
          '^/upload': '/upload'
        }
      }
    }
  },
  publicPath: '/',
  assetsDir: 'static',
  productionSourceMap: false,
  css: {
    loaderOptions: {
      css: {
        // 这里的选项会传递给 css-loader
      }
    }
  },
  configureWebpack: {
    resolve: {
      alias: {
        'github-markdown-css': 'github-markdown-css/github-markdown.css'
      }
    }
  }
} 