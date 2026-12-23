import { ref } from 'vue'

const root = import.meta.env.VITE_API || 'http://127.0.0.1:8092/api'

function request(path, method, data) {
  return new Promise((resolve, reject) => {
    uni.request({
      url: root + path, method, data, timeout: 8000,
      success({statusCode, data}) {
        if (statusCode >= 200 && statusCode < 300) resolve(data)
        else reject(new Error(data?.detail || '请检查填写的内容'))
      },
      fail() { reject(new Error('连接失败，请启动本地 Java 服务或检查 VITE_API')) }
    })
  })
}

export function useBoard(query) {
  const rows = ref([])
  const error = ref('')
  const saving = ref(false)
  let revision = 0

  async function refresh() {
    const current = ++revision
    error.value = ''
    try {
      const [path, params] = query()
      const result = await request(path, 'GET', params)
      if (current === revision) rows.value = result
    } catch (e) {
      if (current === revision) error.value = e.message
    }
  }

  async function submit(path, data, method = 'POST', onSuccess) {
    if (saving.value) return
    saving.value = true
    try {
      await request(path, method, data)
      onSuccess?.()
      await refresh()
    } catch (e) {
      await refresh()
      error.value = e.message
    } finally {
      saving.value = false
    }
  }

  return { rows, refresh, error, saving, submit }
}
