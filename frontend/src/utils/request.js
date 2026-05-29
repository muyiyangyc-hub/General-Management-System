import axios from 'axios'

const request = axios.create({
    // 注意：这里要和后端端口保持一致
    baseURL: 'http://localhost:8080',  
    timeout: 30000
})

// request 拦截器
request.interceptors.request.use(config => {
    // 设置默认头
    config.headers['Content-Type'] = 'application/json;charset=utf-8';
    
    // 1. 获取 token
    const user = localStorage.getItem("user") ? JSON.parse(localStorage.getItem("user")) : null
    if (user) {
        config.headers['token'] = user.token;  // 设置请求头
    }

    // 2. 【关键修复】如果是 FormData (文件上传)，删除 Content-Type
    // 让浏览器自动生成带有 boundary 的 multipart/form-data 头
    if (config.data instanceof FormData) {
        delete config.headers['Content-Type'];
    }

    return config
}, error => {
    return Promise.reject(error)
});

// response 拦截器
request.interceptors.response.use(
    response => {
        let res = response.data;
        // 如果是返回的文件
        if (response.config.responseType === 'blob') {
            return res
        }
        // 兼容字符串数据
        if (typeof res === 'string') {
            res = res ? JSON.parse(res) : res
        }
        return res;
    },
    error => {
        console.log('err' + error) // for debug
        return Promise.reject(error)
    }
)

export default request