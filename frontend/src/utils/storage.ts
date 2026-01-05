class Storage {
  private prefix = 'account_app_'

  private getKey(key: string): string {
    return `${this.prefix}${key}`
  }

  set(key: string, value: any): void {
    try {
      const serializedValue = JSON.stringify(value)
      uni.setStorageSync(this.getKey(key), serializedValue)
    } catch (error) {
      console.error('存储失败:', error)
    }
  }

  get<T = any>(key: string): T | null {
    try {
      const serializedValue = uni.getStorageSync(this.getKey(key))
      if (serializedValue) {
        return JSON.parse(serializedValue)
      }
      return null
    } catch (error) {
      console.error('读取存储失败:', error)
      return null
    }
  }

  remove(key: string): void {
    try {
      uni.removeStorageSync(this.getKey(key))
    } catch (error) {
      console.error('删除存储失败:', error)
    }
  }

  clear(): void {
    try {
      uni.clearStorageSync()
    } catch (error) {
      console.error('清空存储失败:', error)
    }
  }
}

export default new Storage()
