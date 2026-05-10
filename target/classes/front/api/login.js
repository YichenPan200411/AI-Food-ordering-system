function employeeLoginApi(data) {
    return $axios({
        url: '/employee/login',
        method: 'post',
        data
    }).then(res => {
        if (res.code === 1) {
            const token = res.data.token;
            if (!token) {
                console.error("❌ No token returned from backend");
                return;
            }

            // ✅ Store token and redirect to backend system
            localStorage.setItem("token", token);
            window.location.href = "/backend/index.html";
        } else {
            console.error("❌ Login failed:", res.msg);
            alert(res.msg || "登录失败");
        }
    }).catch(err => {
        console.error("❌ Login error:", err);
    });
}


function loginApi(data) {
    return $axios({
      'url': '/user/login',
      'method': 'post',
      data
    })
}

function sendMsgApi(data) {
    return $axios({
        'url': '/user/sendMsg',
        'method': 'post',
        data
    })
}

function loginoutApi() {
  return $axios({
    'url': '/user/loginout',
    'method': 'post',
  })
}

  