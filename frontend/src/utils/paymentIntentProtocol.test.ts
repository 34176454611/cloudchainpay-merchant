import { describe, expect, it } from 'vitest'
import { amountBaseUnits, canonicalize, derivePaymentId, deriveRecipientCommitment, profileHash } from './paymentIntentProtocol'
import ethereumChain from '../data/eip155.ethereum-mainnet.json'
import ethereumAsset from '../data/asset.usdt.ethereum.json'

describe('Payment Intent v0.1 protocol primitives', () => {
  it('canonicalizes JSON deterministically', () => {
    expect(canonicalize({ z: 1, a: 'USDT', nested: { y: true, x: null } }))
      .toBe('{"a":"USDT","nested":{"x":null,"y":true},"z":1}')
  })
  it('rejects values outside the safe JSON number model', () => {
    expect(() => canonicalize(Number.NaN)).toThrow()
    expect(() => canonicalize(Number.MAX_SAFE_INTEGER + 1)).toThrow()
  })
  it('derives the CP-ENC-1 Payment ID known-answer vector', async () => {
    const nonce = new Uint8Array(16).fill(1)
    expect(await derivePaymentId('dns:merchant.example.com', 'order-123', nonce))
      .toBe('ccp1_aa1aabc1c5afc33508c46d12e61d07ad1754a0031944cf8df564ffd5270c6fe4')
  })
  it('derives a chain-scoped recipient commitment known-answer vector', async () => {
    expect(await deriveRecipientCommitment('eip155:1', '0x1111111111111111111111111111111111111111'))
      .toBe('e86f96e655c72a01344fb982587595a8f29bda40edd4c79a7ca61c86d49ceed8')
    expect(await deriveRecipientCommitment('eip155:56', '0x1111111111111111111111111111111111111111'))
      .not.toBe('e86f96e655c72a01344fb982587595a8f29bda40edd4c79a7ca61c86d49ceed8')
  })
  it('converts decimal amounts without floating point', () => {
    expect(amountBaseUnits('25.000001', 6)).toBe('25000001')
    expect(amountBaseUnits('0.1', 6)).toBe('100000')
    expect(() => amountBaseUnits('0', 6)).toThrow()
    expect(() => amountBaseUnits('01.2', 6)).toThrow()
    expect(() => amountBaseUnits('1.0000001', 6)).toThrow()
  })
  it('hashes the exact profile documents with domain separation', async () => {
    expect(await profileHash(ethereumChain, 'chain')).toMatch(/^[0-9a-f]{64}$/)
    expect(await profileHash(ethereumAsset, 'asset')).toMatch(/^[0-9a-f]{64}$/)
    expect(await profileHash(ethereumChain, 'asset')).not.toBe(await profileHash(ethereumChain, 'chain'))
  })
})
