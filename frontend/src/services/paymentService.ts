import api from "./api";

import type { ApiResponse } from "../types/auth.types";

import type {
  Payment,
  PaymentRequest,
  PaymentPage,
  PaymentPartyType,
} from "../types/payment.types";

export const paymentService = {
  async create(
    type: PaymentPartyType,
    partyId: string,
    payload: PaymentRequest,
  ): Promise<Payment> {
    const { data } = await api.post<ApiResponse<Payment>>(
      `/payments/${type}/${partyId}`,
      payload,
    );

    return data.data;
  },

  async getHistory(
    type: PaymentPartyType,
    partyId: string,
    page = 0,
    size = 10,
  ): Promise<PaymentPage> {
    const { data } = await api.get<ApiResponse<PaymentPage>>(
      `/payments/${type}/${partyId}`,
      {
        params: { page, size },
      },
    );

    return data.data;
  },
};
