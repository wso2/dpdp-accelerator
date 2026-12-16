/*
 * Copyright (c) 2026, WSO2 LLC. (https://www.wso2.com).
 *
 * WSO2 LLC. licenses this file to you under the Apache License,
 * Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */

import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'

// The shared test setup swaps the HTTP backend for a file reader; these tests
// are about the HTTP requests themselves.
vi.unmock('i18next-http-backend')

type FetchMock = ReturnType<
  typeof vi.fn<(input: RequestInfo | URL, init?: RequestInit) => Promise<Response>>
>

let fetchMock: FetchMock

function translationRequests(language: string): RequestInit[] {
  return fetchMock.mock.calls
    .filter(([input]) => String(input).includes(`/i18n/${language}/`))
    .map(([, init]) => init ?? {})
}

async function loadI18n(): Promise<typeof import('../i18n/i18n')> {
  vi.resetModules()
  const module = await import('../i18n/i18n')
  await module.i18nReady
  return module
}

beforeEach(() => {
  fetchMock = vi.fn(async () => new Response('{}', { status: 200 }))
  vi.stubGlobal('fetch', fetchMock)
})

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('translation loading', () => {
  it('revalidates every translation file with the server', async () => {
    await loadI18n()

    const urls = fetchMock.mock.calls.map(([input]) => String(input))
    expect(urls.some((url) => url.endsWith('/i18n/en/common.json'))).toBe(true)
    expect(urls.some((url) => url.endsWith('/i18n/en/catalog.json'))).toBe(true)
    const requests = translationRequests('en')
    expect(requests.length).toBeGreaterThan(0)
    requests.forEach((init) => {
      expect(init).toMatchObject({ cache: 'no-cache', credentials: 'same-origin', mode: 'cors' })
    })
  })

  it('fetches a newly chosen language the same way', async () => {
    const { default: i18n } = await loadI18n()

    await i18n.changeLanguage('hi')

    const requests = translationRequests('hi')
    expect(requests.length).toBeGreaterThan(0)
    requests.forEach((init) => {
      expect(init).toMatchObject({ cache: 'no-cache', credentials: 'same-origin', mode: 'cors' })
    })
  })
})
