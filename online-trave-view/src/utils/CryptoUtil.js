import CryptoJS from 'crypto-js'

/**
 * 加密工具类
 * 实现密码的双重加密（MD5 + AES）和解密
 * 
 * 加密流程：
 * 1. 密码先进行 MD5 加密（不可逆）
 * 2. MD5 加密结果再进行 AES 加密（可逆）
 * 3. 最终结果发送到后端
 * 
 * 解密流程：
 * 1. 使用 AES 解密得到 MD5 值
 * 2. 将用户输入的密码进行 MD5 加密
 * 3. 比较两个 MD5 值是否相同
 * 
 * 使用场景：
 * - 登录密码加密
 * - 注册密码加密
 * - 修改密码加密
 * - 新增用户密码加密
 */
class CryptoUtil {
  /**
   * 获取加密密钥
   * 从环境变量中获取 AES 加密的密钥
   * 密钥配置在 .env 文件中：VUE_APP_CRYPTO_AES_KEY
   * 
   * @returns {string} 加密密钥
   * @example
   * .env 文件中的配置
   *  VUE_APP_CRYPTO_AES_KEY=online-travel-system-secret-key-2024
   */
  static getSecretKey() {
    // 优先使用环境变量中的密钥
    const envKey = process.env.VUE_APP_CRYPTO_AES_KEY
    if (envKey) {
      return envKey
    }
    // 如果环境变量中没有配置，使用默认密钥
    return 'online-travel-system-secret-key-2024'
  }

  /**
   * AES 加密基础方法
   * 使用 ECB 模式和 Pkcs7 填充进行加密
   * 
   * @param {string} data - 需要加密的数据
   * @returns {string} 加密后的字符串
   * @throws {Error} 加密失败时抛出错误
   * 
   * @example
   * 加密数据
   * const encrypted = CryptoUtil.encrypt('hello')
   *  返回: "U2FsdGVkX1+xxxxxxxxxxxxxxxxxxxxx"
   */
  static encrypt(data) {
    if (!data) return ''
    try {
      // 将密钥转换为 CryptoJS 可用的格式
      const key = CryptoJS.enc.Utf8.parse(this.getSecretKey())
      
      // 使用 AES 加密
      // mode: ECB - 电子密码本模式，每个块独立加密
      // padding: Pkcs7 - 填充方式，确保数据长度是块大小的整数倍
      const encrypted = CryptoJS.AES.encrypt(data, key, {
        mode: CryptoJS.mode.ECB,
        padding: CryptoJS.pad.Pkcs7
      })
      
      return encrypted.toString()
    } catch (error) {
      console.error('加密失败:', error)
      throw new Error('加密失败')
    }
  }

  /**
   * AES 解密基础方法
   * 使用相同的密钥和配置进行解密
   * 
   * @param {string} encryptedData - 加密后的数据
   * @returns {string} 解密后的原始数据
   * @throws {Error} 解密失败时抛出错误
   * 
   * @example
   *  解密数据
   * const decrypted = CryptoUtil.decrypt('U2FsdGVkX1+xxxxxxxxxxxxxxxxxxxxx')
   *  返回: "hello"
   */
  static decrypt(encryptedData) {
    if (!encryptedData) return ''
    try {
      // 将密钥转换为 CryptoJS 可用的格式
      const key = CryptoJS.enc.Utf8.parse(this.getSecretKey())
      
      // 使用 AES 解密
      // 使用与加密相同的配置（ECB 模式和 Pkcs7 填充）
      const decrypted = CryptoJS.AES.decrypt(encryptedData, key, {
        mode: CryptoJS.mode.ECB,
        padding: CryptoJS.pad.Pkcs7
      })
      
      // 将解密结果转换为字符串
      return decrypted.toString(CryptoJS.enc.Utf8)
    } catch (error) {
      console.error('解密失败:', error)
      throw new Error('解密失败')
    }
  }

  /**
   * 密码加密专用方法
   * 实现双重加密：MD5 + AES
   * 
   * 加密步骤：
   * 1. 使用 MD5 对密码进行不可逆加密
   * 2. 对 MD5 加密结果进行 AES 加密
   * 
   * @param {string} password - 原始密码
   * @returns {string} 双重加密后的密码
   * @throws {Error} 加密失败时抛出错误
   * 
   * @example
   *  加密密码
   * const encryptedPassword = CryptoUtil.encryptPassword('123456')
   *  过程：
   *  1. MD5('123456') -> 'e10adc3949ba59abbe56e057f20f883e'
   *  2. AES('e10adc3949ba59abbe56e057f20f883e') -> 'U2FsdGVkX1+xxxxxxxxxxxxxxxxxxxxx'
   */
  static encryptPassword(password) {
    if (!password) return ''
    try {
      // 第一步：MD5 加密（不可逆）
      // 将密码转换为 32 位的 MD5 哈希值
      const md5Password = CryptoJS.MD5(password).toString()
      
      // 第二步：AES 加密（可逆）
      // 对 MD5 值进行 AES 加密，确保传输安全
      return this.encrypt(md5Password)
    } catch (error) {
      console.error('密码加密失败:', error)
      throw new Error('密码加密失败')
    }
  }

  /**
   * 密码验证方法
   * 验证用户输入的密码是否与加密存储的密码匹配
   * 
   * 验证步骤：
   * 1. 对输入的密码进行 MD5 加密
   * 2. 解密存储的密码得到 MD5 值
   * 3. 比较两个 MD5 值是否相同
   * 
   * @param {string} password - 用户输入的密码
   * @param {string} encryptedPassword - 加密存储的密码
   * @returns {boolean} 密码是否匹配
   * 
   * @example
   *  验证密码
   * const isMatch = CryptoUtil.verifyPassword('123456', 'U2FsdGVkX1+xxxxxxxxxxxxxxxxxxxxx')
   *  过程：
   *  1. MD5('123456') -> 'e10adc3949ba59abbe56e057f20f883e'
   * 2. AES解密('U2FsdGVkX1+xxxxxxxxxxxxxxxxxxxxx') -> 'e10adc3949ba59abbe56e057f20f883e'
   *  3. 比较两个 MD5 值是否相同
   */
  static verifyPassword(password, encryptedPassword) {
    if (!password || !encryptedPassword) return false
    try {
      // 1. 对输入的密码进行 MD5 加密
      const md5Password = CryptoJS.MD5(password).toString()
      
      // 2. 解密存储的密码，得到 MD5 值
      const decryptedPassword = this.decrypt(encryptedPassword)
      
      // 3. 比较两个 MD5 值是否相同
      return md5Password === decryptedPassword
    } catch (error) {
      console.error('密码验证失败:', error)
      return false
    }
  }
}

export default CryptoUtil 