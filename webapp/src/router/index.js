import Vue from "vue";
import VueRouter from "vue-router";
import store from "@/store";
import { Message } from 'element-ui';
import MainLayout from '@/views/layout/MainLayout.vue';
import AdminLayout from '@/views/layout/AdminLayout.vue';

Vue.use(VueRouter);

// 解决重复导航的问题
const originalPush = VueRouter.prototype.push;
VueRouter.prototype.push = function push(location) {
  return originalPush.call(this, location).catch(err => {
    if (err.name !== 'NavigationDuplicated') throw err;
  });
};

const routes = [
  {
    path: "/",
    component: MainLayout,
    redirect: "/home",
    children: [
      {
        path: "home",
        name: "Home",
        component: () => import("@/views/Home"),
        meta: { title: '首页', icon: 'el-icon-s-home' }
      },
      {
        path: "products",
        name: "ProductList",
        component: () => import("@/views/products/ProductList.vue"),
        meta: { title: '汉服', icon: 'el-icon-goods' }
      },
      {
        path: "products/:id",
        name: "ProductDetail",
        component: () => import("@/views/products/ProductDetail.vue"),
        meta: { title: '汉服详情', activeMenu: '/products' },
        hidden: true
      },
      {
        path: "cart",
        name: "Cart",
        component: () => import("@/views/cart/Cart.vue"),
        meta: { requiresAuth: true, title: '购物车', icon: 'el-icon-shopping-cart-2' }
      },
      {
        path: "order/confirm",
        name: "OrderConfirm",
        component: () => import("@/views/order/OrderConfirm.vue"),
        meta: { requiresAuth: true, title: '确认订单' }
      },
      {
        path: "orders",
        name: "Orders",
        component: () => import("@/views/order/OrderList.vue"),
        meta: { requiresAuth: true, title: '我的订单', icon: 'el-icon-s-order' }
      },
      {
        path: "profile",
        name: "Profile",
        component: () => import("@/views/user/Profile.vue"),
        meta: { requiresAuth: true, title: '个人中心', icon: 'el-icon-user' }
      },
      {
        path: 'favorites',
        name: 'MyFavorites',
        component: () => import('@/views/user/MyFavorites'),
        meta: { title: '我的收藏', icon: 'el-icon-star-off', requiresAuth: true }
      },
      {
        path: "message",
        name: "MessageList",
        component: () => import("@/views/message/List"),
        meta: { title: '留言板', icon: 'el-icon-chat-line-round' }
      }
    ]
  },
  {
    path: '/celebrity',
    component: MainLayout,
    children: [
      {
        path: '',
        name: 'CelebrityList',
        component: () => import('@/views/celebrity/List'),
        meta: { title: '汉服名人录', icon: 'el-icon-user' }
      },
      {
        path: ':id',
        name: 'CelebrityDetail',
        component: () => import('@/views/celebrity/Detail'),
        meta: { title: '名人详情', activeMenu: '/celebrity' },
        hidden: true
      }
    ]
  },
  {
    path: '/history',
    component: MainLayout,
    children: [
      {
        path: '',
        name: 'HistoryList',
        component: () => import('@/views/history/List'),
        meta: { title: '汉服历史', icon: 'el-icon-time' }
      },
      {
        path: ':id',
        name: 'HistoryDetail',
        component: () => import('@/views/history/Detail'),
        meta: { title: '历史详情', activeMenu: '/history' },
        hidden: true
      }
    ]
  },
  {
    path: "/craft",
    component: MainLayout,
    children: [
      {
        path: "list",
        name: "CraftList",
        component: () => import("@/views/craft/CraftList"),
        meta: { title: '汉服制作工艺', icon: 'el-icon-scissors' }
      },
      {
        path: ":id",
        name: "CraftDetail",
        component: () => import("@/views/craft/CraftDetail"),
        meta: { title: '工艺详情', activeMenu: '/craft/list' },
        hidden: true
      }
    ]
  },
  {
    path: "/activity",
    component: MainLayout,
    children: [
      {
        path: "list",
        name: "ActivityList",
        component: () => import("@/views/activity/ActivityList"),
        meta: { title: '汉服活动', icon: 'el-icon-date' }
      },
      {
        path: ":id",
        name: "ActivityDetail",
        component: () => import("@/views/activity/ActivityDetail"),
        meta: { title: '活动详情', activeMenu: '/activity/list' },
        hidden: true
      }
    ]
  },
  {
    path: '/forum',
    component: MainLayout,
    redirect: '/forum/topics',
    children: [
      {
        path: 'topics',
        name: 'TopicList',
        component: () => import('@/views/forum/TopicList'),
        meta: { title: '交流论坛', icon: 'el-icon-chat-dot-round' }
      },
      {
        path: 'topics/:id',
        name: 'TopicDetail',
        component: () => import('@/views/forum/TopicDetail'),
        meta: { title: '主题详情', activeMenu: '/forum/topics' },
        hidden: true
      }
    ]
  },
  {
    path: "/admin",
    component: AdminLayout,
    meta: { 
      title: '系统管理',
      icon: 'el-icon-setting',
      roles: ['admin'],
      requiresAdmin: true
    },
    children: [
      {
        path: "",
        name: "Dashboard",
        component: () => import('@/views/admin/Dashboard'),
        meta: { title: '看板', icon: 'el-icon-data-analysis' }
      },
      {
        path: "user",
        name: "UserManagement",
        component: () => import("@/views/admin/UserManagement"),
        meta: { title: '用户管理' }
      },
      {
        path: "category",
        name: "CategoryManagement",
        component: () => import("@/views/admin/CategoryManagement"),
        meta: { title: '目录管理' }
      },
      {
        path: "craft",
        name: "CraftManagement",
        component: () => import("@/views/admin/CraftManagement"),
        meta: { title: '汉服制作工艺管理' }
      },
      {
        path: "activity",
        name: "ActivityManagement",
        component: () => import("@/views/admin/ActivityManagement"),
        meta: { title: '汉服活动管理' }
      },
      {
        path: "products",
        name: "ProductManagement",
        component: () => import("@/views/admin/ProductManagement"),
        meta: { title: '汉服管理' }
      },
      {
        path: "orders",
        name: "OrderManagement",
        component: () => import("@/views/admin/OrderManagement"),
        meta: { title: '订单管理' }
      },
      {
        path: 'message',
        component: () => import('@/views/admin/message/List.vue'),
        name: 'AdminMessageList',
        meta: { title: '留言管理', requiresAuth: true }
      },
      {
        path: 'forum',
        component: () => import('@/views/admin/forum/List.vue'),
        meta: { title: '论坛管理' }
      },
      {
        path: "news",
        name: "NewsManagement",
        component: () => import("@/views/admin/news/List"),
        meta: { title: '资讯管理' }
      },
    ],
  },
  {
    path: "/login",
    name: "Login",
    component: () => import("@/views/auth/Login"),
    meta: { title: '登录' }
  },
  {
    path: "/register",
    name: "Register",
    component: () => import("@/views/auth/Register.vue"),
    meta: { requiresGuest: true }
  },
  {
    path: '/message',
    component: () => import('@/views/message/List.vue'),
    name: 'StandaloneMessageList',
    meta: { title: '留言板' }
  },
  {
    path: "/news",
    component: MainLayout,
    children: [
      {
        path: "",
        name: "NewsList",
        component: () => import("@/views/news/List"),
        meta: { title: '汉服资讯', icon: 'el-icon-news' }
      },
      {
        path: "detail/:id",
        name: "NewsDetail",
        component: () => import("@/views/news/Detail"),
        meta: { title: '资讯详情', activeMenu: '/news' },
        hidden: true
      }
    ]
  },
  {
    path: '/admin/news',
    component: AdminLayout,
    children: [
      {
        path: '',
        name: 'AdminNewsList',
        component: () => import('@/views/admin/news/List'),
        meta: { title: '资讯管理', requiresAdmin: true }
      }
    ]
  },
  {
    path: '*',
    redirect: '/404'
  }
];

const router = new VueRouter({
  mode: "history",
  base: process.env.BASE_URL,
  routes,
});

// 全局前置守卫
router.beforeEach(async (to, from, next) => {
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth);
  const requiresAdmin = to.matched.some(record => record.meta.requiresAdmin);
  const requiresGuest = to.matched.some(record => record.meta.requiresGuest);
  const needsLoginState = requiresAuth || requiresAdmin || requiresGuest;
  const isLoggedIn = needsLoginState
    ? await store.dispatch("user/checkLoginStatus")
    : store.getters["user/isAuthenticated"];
  
  // 需要登录的页面
  if (requiresAuth || requiresAdmin) {
    if (!isLoggedIn) {
      next({
        path: '/login',
        query: { redirect: to.fullPath }
      });
      return;
    }
    
    // 需要管理员权限的页面
    if (requiresAdmin) {
      const userInfo = store.state.user.userInfo;
      
      if (userInfo && userInfo.role === "admin") {
        next();
      } else {
        Message.error('您没有权限访问管理页面');
        if (from.name) {
          next(false); // 留在当前页面
        } else {
          next('/'); // 如果没有来源页面，则跳转到首页
        }
      }
      return;
    }
  }
  
  // 需要未登录状态的页面（如登录页、注册页）
  if (requiresGuest) {
    if (isLoggedIn) {
      next('/');
      return;
    }
  }
  
  next();
});

export default router;
