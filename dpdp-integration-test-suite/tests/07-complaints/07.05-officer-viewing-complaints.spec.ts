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

import { test, expect, loginAsDpo } from '../../fixtures/auth.fixtures'
import { ComplaintCaseDetailPage } from '../../pages/ComplaintCaseDetailPage'
import { ComplaintQueuePage } from '../../pages/ComplaintQueuePage'
import { seedComplaintViaApi } from '../../utils/complaintSetup'

/**
 * A Complaint Officer viewing the org-wide queue and one case's detail -
 * ComplaintQueuePage.tsx / ComplaintCaseDetailPage.tsx at /complaint-management and
 * /complaint-management/:id. Reached with the `dpdp-consent-dpo` persona - the only role holding
 * the `:any` complaint scopes.
 */
test.describe('Complaint Officer viewing the queue and a case (UI)', () => {
  test('07.05.01 - The queue table shows reference id, user, category, priority, status, SLA and updated columns', async ({
    browser,
    userComplaintApi,
  }) => {
    await seedComplaintViaApi(userComplaintApi, 'OTHER', 'queue-columns')
    const officerPage = await loginAsDpo(browser)
    const queuePage = new ComplaintQueuePage(officerPage)
    await queuePage.goto()

    await expect(queuePage.table).toBeVisible()
    for (const header of ['Reference ID', 'User', 'Category', 'Priority', 'Status', 'SLA', 'Updated']) {
      await expect(queuePage.table.getByRole('columnheader', { name: header })).toBeVisible()
    }
    await expect(queuePage.rows.first()).toBeVisible()
    await officerPage.context().close()
  })

  test('07.05.02 - Opening a case from the queue navigates to its detail page showing the same reference id', async ({
    browser,
    userComplaintApi,
  }) => {
    const seeded = await seedComplaintViaApi(userComplaintApi, 'OTHER', 'queue-open-case')
    const officerPage = await loginAsDpo(browser)
    const queuePage = new ComplaintQueuePage(officerPage)
    await queuePage.goto()
    await queuePage.setRowsPerPage(25)

    await queuePage.openByReferenceId(seeded.referenceId)
    await expect(officerPage).toHaveURL(/\/complaint-management\/[^/]+$/)
    await expect(officerPage.getByRole('heading', { name: seeded.referenceId })).toBeVisible()
    await officerPage.context().close()
  })

  test('07.05.03 - Navigating to an unknown case id shows the not-found state with a way back to the queue', async ({
    browser,
  }) => {
    const officerPage = await loginAsDpo(browser)
    const caseDetailPage = new ComplaintCaseDetailPage(officerPage)
    await caseDetailPage.goto('00000000-0000-0000-0000-000000000000')

    await expect(caseDetailPage.notFoundHeading).toBeVisible()
    await caseDetailPage.backButton.click()
    await expect(officerPage).toHaveURL(/\/complaint-management$/)
    await officerPage.context().close()
  })
})
