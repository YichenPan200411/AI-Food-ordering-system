/* 自定义trim */
function trim (str) {  //删除左右两端的空格,自定义的trim()方法
  return str == undefined ? "" : str.replace(/(^\s*)|(\s*$)/g, "")
}

//获取url地址上面的参数
function requestUrlParam(argname){
  var url = location.href
  var arrStr = url.substring(url.indexOf("?")+1).split("&")
  for(var i =0;i<arrStr.length;i++)
  {
      var loc = arrStr[i].indexOf(argname+"=")
      if(loc!=-1){
          return arrStr[i].replace(argname+"=","").replace("?","")
      }
  }
  return ""
}

// 获取菜品分类列表（用于添加菜品页面的下拉框）
const getCategoryList = (params) => {
    return $axios({
        url: '/category/list',
        method: 'get',
        params
    })
}

// 如果需要导出

const addDish = (params) => {
    return $axios({
        url: '/dish',
        method: 'post',
        data: { ...params }
    })
}

const queryDishList = (params) => {
    return $axios({
        url: '/dish/list',
        method: 'get',
        params
    })
}

const getDishPage = (params) => {
    return $axios({
        url: '/dish/page',
        method: 'get',
        params
    })
}

const searchDishByKeyword = (keyword) => {
    return $axios({
        url: '/dish/search',
        method: 'get',
        params: { keyword }
    })
}
window.getCategoryList = getCategoryList
window.addDish = addDish
window.queryDishList = queryDishList
window.getDishPage = getDishPage
window.searchDishByKeyword = searchDishByKeyword