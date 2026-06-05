<template>
  <div class="news-detail">
    <el-card class="detail-card">
      <div v-if="currentNews" class="detail-content">
        <h1 class="title">{{ currentNews.title }}</h1>
        <div class="meta">
          <span>作者：{{ currentNews.author }}</span>
          <span>分类：{{ currentNews.category }}</span>
          <span>发布时间：{{ currentNews.createTime }}</span>
          <span>浏览量：{{ currentNews.views }}</span>
        </div>
        <div class="cover" v-if="currentNews.coverImage">
          <img :src="currentNews.coverImage" :alt="currentNews.title" />
        </div>
        <div class="markdown-content" v-html="renderedContent"></div>
      </div>

      <!-- 加载状态 -->
      <div v-else-if="loading" class="loading">
        <el-skeleton :rows="10" animated />
      </div>

      <!-- 错误状态 -->
      <div v-else class="error-state">
        <i class="el-icon-warning"></i>
        <p>资讯不存在或已被删除</p>
        <el-button type="primary" @click="$router.push('/news')">返回列表</el-button>
      </div>
    </el-card>
  </div>
</template>

<script>
import { mapState } from 'vuex'
import MarkdownIt from 'markdown-it'
import hljs from 'highlight.js'
import 'highlight.js/styles/github.css'

// 配置 markdown-it
const md = new MarkdownIt({
  html: true,
  linkify: true,
  typographer: true,
  highlight: function (str, lang) {
    if (lang && hljs.getLanguage(lang)) {
      try {
        return hljs.highlight(str, { language: lang }).value
      } catch (__) {}
    }
    return '' // 使用默认的转义
  }
})

export default {
  name: 'NewsDetail',
  computed: {
    ...mapState('news', ['currentNews', 'loading']),
    renderedContent() {
      return this.currentNews ? md.render(this.currentNews.content || '') : ''
    }
  },
  created() {
    this.fetchNewsDetail()
  },
  methods: {
    async fetchNewsDetail() {
      try {
        const id = this.$route.params.id
        await this.$store.dispatch('news/getNewsDetail', id)
      } catch (error) {
        this.$message.error('获取资讯详情失败')
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.news-detail {
  padding: 20px;

  .detail-card {
    max-width: 1000px;
    margin: 0 auto;
  }

  .detail-content {
    .title {
      font-size: 24px;
      font-weight: bold;
      color: var(--primary-color);
      text-align: center;
      margin-bottom: 20px;
    }

    .meta {
      text-align: center;
      color: #909399;
      margin-bottom: 30px;

      span {
        margin: 0 15px;
      }
    }

    .cover {
      margin-bottom: 30px;
      text-align: center;

      img {
        max-width: 100%;
        max-height: 400px;
        object-fit: cover;
      }
    }

    .markdown-content {
      padding: 20px;
      background-color: #fff;
      border-radius: 4px;
      box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Helvetica, Arial, sans-serif;
      font-size: 16px;
      line-height: 1.6;
      word-wrap: break-word;

      ::v-deep {
        h1, h2, h3, h4, h5, h6 {
          margin-top: 24px;
          margin-bottom: 16px;
          font-weight: 600;
          line-height: 1.25;
        }

        h1 {
          font-size: 2em;
          padding-bottom: 0.3em;
          border-bottom: 1px solid #eaecef;
        }

        h2 {
          font-size: 1.5em;
          padding-bottom: 0.3em;
          border-bottom: 1px solid #eaecef;
        }

        h3 { font-size: 1.25em; }
        h4 { font-size: 1em; }
        h5 { font-size: 0.875em; }
        h6 { font-size: 0.85em; color: #6a737d; }

        p {
          margin-top: 0;
          margin-bottom: 16px;
        }

        a {
          color: #0366d6;
          text-decoration: none;
          &:hover { text-decoration: underline; }
        }

        img {
          max-width: 100%;
          height: auto;
          display: block;
          margin: 1em auto;
        }

        pre {
          padding: 16px;
          overflow: auto;
          font-size: 85%;
          line-height: 1.45;
          background-color: #f6f8fa;
          border-radius: 6px;
          margin-bottom: 16px;

          code {
            display: inline;
            max-width: auto;
            padding: 0;
            margin: 0;
            overflow: visible;
            line-height: inherit;
            word-wrap: normal;
            background-color: transparent;
            border: 0;
            font-size: inherit;
          }
        }

        code {
          padding: 0.2em 0.4em;
          margin: 0;
          font-size: 85%;
          background-color: rgba(27, 31, 35, 0.05);
          border-radius: 6px;
          font-family: SFMono-Regular, Consolas, "Liberation Mono", Menlo, monospace;
        }

        blockquote {
          margin: 0 0 16px;
          padding: 0 1em;
          color: #6a737d;
          border-left: 0.25em solid #dfe2e5;

          > :first-child { margin-top: 0; }
          > :last-child { margin-bottom: 0; }
        }

        hr {
          height: 0.25em;
          padding: 0;
          margin: 24px 0;
          background-color: #e1e4e8;
          border: 0;
        }

        ul, ol {
          padding-left: 2em;
          margin-top: 0;
          margin-bottom: 16px;
        }

        ul ul,
        ul ol,
        ol ol,
        ol ul {
          margin-top: 0;
          margin-bottom: 0;
        }

        li {
          word-wrap: break-all;
          > p { margin-top: 16px; }
        }

        table {
          display: block;
          width: 100%;
          overflow: auto;
          margin-top: 0;
          margin-bottom: 16px;
          border-spacing: 0;
          border-collapse: collapse;

          th {
            font-weight: 600;
          }

          th, td {
            padding: 6px 13px;
            border: 1px solid #dfe2e5;
          }

          tr {
            background-color: #fff;
            border-top: 1px solid #c6cbd1;
            &:nth-child(2n) {
              background-color: #f6f8fa;
            }
          }
        }
      }
    }
  }

  .loading {
    padding: 20px;
  }

  .error-state {
    text-align: center;
    padding: 40px 0;

    i {
      font-size: 48px;
      color: #f56c6c;
      margin-bottom: 20px;
    }

    p {
      color: #909399;
      margin-bottom: 20px;
    }
  }
}
</style> 