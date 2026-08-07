import { apiClient, unwrap } from './client'

/** 仅 customer 身份可调用 */
export function becomeMerchant(storeName: string, storeAddress: string) {
  return unwrap<boolean>(
    apiClient.post('/roles/merchant', { storeName, storeAddress }),
  )
}

/** 仅 customer 身份可调用 */
export function becomeRider() {
  return unwrap<boolean>(apiClient.post('/roles/rider'))
}
