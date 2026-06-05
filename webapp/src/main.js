import Vue from "vue";
import App from "./App.vue";
import router from "./router";
import store from "./store";
import ElementUI from "element-ui";
import "element-ui/lib/theme-chalk/index.css";
import "./assets/styles/global.scss";

// 配置消息提示的默认参数
const Message = ElementUI.Message;
const MessageConfig = {
  duration: 3000,  // 显示时间为3秒
  position: 'top-right',  // 从右上角弹出
  showClose: true,  // 显示关闭按钮
  customClass: 'custom-message'  // 自定义样式类名
};

// 重写 Message 方法
['success', 'warning', 'info', 'error'].forEach(type => {
  const originalMethod = Message[type];
  Message[type] = options => {
    if (typeof options === 'string') {
      options = {
        message: options
      };
    }
    return originalMethod({
      ...MessageConfig,
      ...options,
      type
    });
  };
});

// 使用 Element UI
Vue.use(ElementUI);
Vue.prototype.$message = Message;

Vue.config.productionTip = false;

new Vue({
  router,
  store,
  render: (h) => h(App),
}).$mount("#app");
