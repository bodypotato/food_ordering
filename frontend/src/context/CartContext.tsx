import {
  createContext,
  useCallback,
  useContext,
  useMemo,
  useState,
  type ReactNode,
} from 'react'
import type { CartItem } from '../types'

interface CartContextValue {
  items: CartItem[]
  storeId: number | null
  storeName: string | null
  totalAmount: number
  totalCount: number
  addItem: (item: Omit<CartItem, 'goodsQuantity'> & { goodsQuantity?: number }) => void
  updateQuantity: (goodsId: number, quantity: number) => void
  removeItem: (goodsId: number) => void
  clearCart: () => void
}

const CartContext = createContext<CartContextValue | null>(null)

export function CartProvider({ children }: { children: ReactNode }) {
  const [items, setItems] = useState<CartItem[]>([])

  const storeId = items[0]?.storeId ?? null
  const storeName = items[0]?.storeName ?? null

  const addItem = useCallback(
    (item: Omit<CartItem, 'goodsQuantity'> & { goodsQuantity?: number }) => {
      setItems((prev) => {
        if (prev.length > 0 && prev[0].storeId !== item.storeId) {
          if (!window.confirm('购物车已有其他店铺商品，是否清空并添加新商品？')) {
            return prev
          }
          prev = []
        }
        const existing = prev.find((i) => i.goodsId === item.goodsId)
        if (existing) {
          return prev.map((i) =>
            i.goodsId === item.goodsId
              ? { ...i, goodsQuantity: i.goodsQuantity + (item.goodsQuantity ?? 1) }
              : i,
          )
        }
        return [...prev, { ...item, goodsQuantity: item.goodsQuantity ?? 1 }]
      })
    },
    [],
  )

  const updateQuantity = useCallback((goodsId: number, quantity: number) => {
    if (quantity <= 0) {
      setItems((prev) => prev.filter((i) => i.goodsId !== goodsId))
      return
    }
    setItems((prev) => prev.map((i) => (i.goodsId === goodsId ? { ...i, goodsQuantity: quantity } : i)))
  }, [])

  const removeItem = useCallback((goodsId: number) => {
    setItems((prev) => prev.filter((i) => i.goodsId !== goodsId))
  }, [])

  const clearCart = useCallback(() => setItems([]), [])

  const totalAmount = items.reduce((sum, i) => sum + i.goodsPrice * i.goodsQuantity, 0)
  const totalCount = items.reduce((sum, i) => sum + i.goodsQuantity, 0)

  const value = useMemo(
    () => ({
      items,
      storeId,
      storeName,
      totalAmount,
      totalCount,
      addItem,
      updateQuantity,
      removeItem,
      clearCart,
    }),
    [items, storeId, storeName, totalAmount, totalCount, addItem, updateQuantity, removeItem, clearCart],
  )

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>
}

export function useCart() {
  const ctx = useContext(CartContext)
  if (!ctx) throw new Error('useCart must be used within CartProvider')
  return ctx
}
