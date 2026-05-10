(function (win) {
  axios.defaults.headers['Content-Type'] = 'application/json;charset=utf-8';

  const service = axios.create({
    baseURL: '/',
    timeout: 1000000,
    headers: {
      'Content-Type': 'application/json;charset=utf-8'
    }
  });

  // ✅ Request Interceptor
  service.interceptors.request.use(config => {
    // 🔒 Attach JWT token if available
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = 'Bearer ' + token;
      console.log('📦 Attached token:', token);
    }

    // GET param handling
    if (config.method === 'get' && config.params) {
      let url = config.url + '?';
      for (const propName of Object.keys(config.params)) {
        const value = config.params[propName];
        const part = encodeURIComponent(propName) + "=";
        if (value !== null && typeof value !== "undefined") {
          if (typeof value === 'object') {
            for (const key of Object.keys(value)) {
              const params = propName + '[' + key + ']';
              const subPart = encodeURIComponent(params) + "=";
              url += subPart + encodeURIComponent(value[key]) + "&";
            }
          } else {
            url += part + encodeURIComponent(value) + "&";
          }
        }
      }
      url = url.slice(0, -1);
      config.params = {};
      config.url = url;
    }

    return config;
  }, error => {
    console.log(error);
    return Promise.reject(error);
  });

  // ✅ Response Interceptor
  service.interceptors.response.use(res => {
    if (res.data.code === 0 && res.data.msg === 'NOTLOGIN') {
      console.log('❌ NOTLOGIN redirect triggered');
      localStorage.removeItem('token');
      window.top.location.href = '/backend/page/login/login.html';
      return Promise.reject('NOTLOGIN');
    } else {
      return res.data;
    }
  }, error => {
    console.log('❌ Response Error:', error);
    let { message } = error;
    if (message === "Network Error") {
      message = "后端接口连接异常";
    } else if (message.includes("timeout")) {
      message = "系统接口请求超时";
    } else if (message.includes("Request failed with status code")) {
      message = "系统接口" + message.substr(message.length - 3) + "异常";
    }
    window.ELEMENT.Message({
      message: message,
      type: 'error',
      duration: 5 * 1000
    });
    return Promise.reject(error);
  });

  win.$axios = service;
})(window);
