(function (win) {
    axios.defaults.headers['Content-Type'] = 'application/json;charset=utf-8'

    // 创建 axios 实例
    const service = axios.create({
        baseURL: '/',
        timeout: 1000000
    });

    // ✅ request 拦截器
    service.interceptors.request.use(
        config => {
            // ✅ 自动附加 token（给员工登录用）
            const token = localStorage.getItem("token");
            if (token) {
                config.headers['Authorization'] = 'Bearer ' + token;
                console.log("📦 Attached token:", token);
            }

            // ✅ GET 参数序列化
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
        },
        error => Promise.reject(error)
    );

    // ✅ response 拦截器
    service.interceptors.response.use(
        res => {
            console.log('✅ 响应拦截器:', res);
            if (res.data.code === 0 && res.data.msg === 'NOTLOGIN') {
                window.top.location.href = '/backend/page/login/login.html'; // 如果是员工端，跳后台登录页
                return Promise.reject('未登录');
            }
            return res.data;
        },
        error => {
            let { message } = error;
            if (message === "Network Error") {
                message = "后端接口连接异常";
            } else if (message.includes("timeout")) {
                message = "系统接口请求超时";
            } else if (message.includes("Request failed with status code")) {
                message = "系统接口" + message.substr(message.length - 3) + "异常";
            }

            if (window.vant?.Notify) {
                window.vant.Notify({
                    message,
                    type: 'warning',
                    duration: 5000
                });
            } else {
                alert(message);
            }

            return Promise.reject(error);
        }
    );

    win.$axios = service;
})(window);
