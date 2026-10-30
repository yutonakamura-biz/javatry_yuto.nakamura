/*
 * Copyright 2019-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language
 * governing permissions and limitations under the License.
 */
package org.docksidestage.bizfw.basic.buyticket;

/**
 * @author jflute
 */
public class TicketBooth {

    // ===================================================================================
    //                                                                          Definition
    //                                                                          ==========
    private static final int MAX_QUANTITY = 10;
    private static final int ONE_DAY_PRICE = 7400; // when 2019/06/15
    private static final int TWO_DAY_PRICE = 13200;

    // ===================================================================================
    //                                                                           Attribute
    //                                                                           =========
    private int quantity = MAX_QUANTITY;
    private Integer salesProceeds; // null allowed: until first purchase

    // ===================================================================================
    //                                                                         Constructor
    //                                                                         ===========
    public TicketBooth() {
    }

    // ===================================================================================
    //                                                                          Buy Ticket
    //                                                                          ==========
    // you can rewrite comments for your own language by jflute
    // e.g. Japanese
    // /**
    // * 1Dayパスポートを買う、パークゲスト用のメソッド。
    // * @param handedMoney パークゲストから手渡しされたお金(金額) (NotNull, NotMinus)
    // * @throws TicketSoldOutException ブース内のチケットが売り切れだったら
    // * @throws TicketShortMoneyException 買うのに金額が足りなかったら
    // */
    /**
     * Buy one-day passport, method for park guest.
     * @param handedMoney The money (amount) handed over from park guest. (NotNull, NotMinus)
     * @throws TicketSoldOutException When ticket in booth is sold out.
     * @throws TicketShortMoneyException When the specified money is short for purchase.
     */

    public class Ticket {
        boolean used = false;

        // TWO_DAY_PRICEと場合分けしたいけど、classに引数を渡す方法がわからない...
        public int getDisplayPrice() {
            return (ONE_DAY_PRICE);
        }

        public boolean isAlreadyIn() {
            return (used);
        }
        public void doInPark() {
            used = true;
        }
    }
    // static class にできます（圧力）と言われるが、なんで推されてるんだろう？
    // インスタンス間で値を共有したくないから static にしたくないんだけど...
    // インスタンスを複数作れば、static にしない意味が生まれるから下線が消えるか？



    public Ticket buyOneDayPassport(Integer handedMoney) {
        if (quantity <= 0) {
            throw new TicketSoldOutException("Sold out");
        }
        if (handedMoney < ONE_DAY_PRICE) {
            throw new TicketShortMoneyException("Short money: " + handedMoney);
        }
        --quantity;
        Ticket OneDayTicket = new Ticket();
        if (salesProceeds != null) { // second or more purchase
            salesProceeds = salesProceeds + ONE_DAY_PRICE;
        } else { // first purchase
            salesProceeds = ONE_DAY_PRICE;
        }
        return (OneDayTicket);
    }

    public TicketBuyResult buyTwoDayPassport(Integer handedMoney) {
        if(quantity <= 0) {
            throw new TicketSoldOutException("Sold out");
        }
        if(handedMoney < TWO_DAY_PRICE) {
            throw new TicketShortMoneyException("Short money: " + handedMoney);
        }
        quantity--;

        class TicketBuyResult {
            public Ticket getTicket() {
                Ticket TwoDayTicket = new Ticket();
                return (TwoDayTicket);
            }

            public int getChange() {
            }
        }


        TicketBuyResult result = new TicketBuyResult();
        if(salesProceeds != null) {
            salesProceeds += handedMoney;
        }
        else {
            salesProceeds = TWO_DAY_PRICE;
        }
        return (result);
    }
    // お釣りを変数に入れてから return すべきか迷った
    // handedMoney から 値段を引いているから内容は自明だし、変数に入れた後すぐ return するから不要だと判断
    // TwoDayPassport はまた別で quantity を持つべきか？

    public static class TicketSoldOutException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public TicketSoldOutException(String msg) {
            super(msg);
        }
    }

    public static class TicketShortMoneyException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public TicketShortMoneyException(String msg) {
            super(msg);
        }
    }

    // ===================================================================================
    //                                                                            Accessor
    //                                                                            ========
    public int getQuantity() {
        return quantity;
    }

    public Integer getSalesProceeds() {
        return salesProceeds;
    }


}
