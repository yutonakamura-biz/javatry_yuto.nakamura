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

import org.docksidestage.bizfw.basic.buyticket.TicketBooth.TicketShortMoneyException;
import org.docksidestage.bizfw.basic.buyticket.TicketBooth.TicketSoldOutException;


// TODO done nakamura ここに定義すると、OneDayのbuyメソッドのJavaDocが付いてしまう by jflute (2026/11/04)
// 外にうつしてコンストラクタを作ったところで、久保さんがあらかじめ Ticket.java を作ってくださってたことに気づいた...
// 学び：publicクラスとファイル名は合わせないといけない（インナークラスだったからこのファイル内に Ticket を作っても怒られなかった）
//public class Ticket {
//    boolean used = false;
//
//    // TWO_DAY_PRICEと場合分けしたいけど、classに引数を渡す方法がわからない...
//    // TODO done nakamura hint1: Step03, Step04 を見てみましょう by jflute (2026/11/04)
//    private  final String ticketType;
//
//    public  Ticket(String ticketType) {
//        this.ticketType = ticketType;
//    }
//
//    public int getDisplayPrice() {
//        return ();
//    }
//
//    public boolean isAlreadyIn() {
//        return (used);
//    }
//
//    public void doInPark() {
//        used = true;
//    }
//}
// static class にできます（圧力）と言われるが、なんで推されてるんだろう？
// インスタンス間で値を共有したくないから static にしたくないんだけど...
// インスタンスを複数作れば、static にしない意味が生まれるから下線が消えるか？

//これも同名ファイルを作って移動させないとダメっぽい
//public class TicketBuyResult {
//    public Ticket getTicket() {
//        Ticket TwoDayTicket = new Ticket();
//        return (TwoDayTicket);
//    }
//
//    public int getChange() {
//    }
//}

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
    // #1on1: 2Dayパスポートはもうないらしい (2026/11/04)

    // ===================================================================================
    //                                                                           Attribute
    //                                                                           =========
    // #1on1: twoDay作ったときに在庫迷った？ (2026/11/04)
    // $quantityを分けるかどうか？
    // 迷ったのであればOK。業務を想像することが大事。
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
    // #1on1: JavaDocコメント自体のお話 (2026/11/04)
    // 他にも、TSDoc, JSDoc, KDoc, ... /** */
    //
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
    public Ticket buyOneDayPassport(Integer handedMoney) {
        checkAvailability(handedMoney, ONE_DAY_PRICE);
        --quantity;
        // TODO done nakamura 変数名、先頭小文字慣習なのでrename修正を by jflute (2026/11/04)
        // メソッド名、変数は先頭小文字。クラス名は先頭大文字。
        Ticket oneDayTicket = new Ticket(ONE_DAY_PRICE);
        addSalesProceeds(ONE_DAY_PRICE);
        return (oneDayTicket);
    }


    // TODO done nakamura 何このクラスエラー (cannot be resolved to a type) が出ている by jflute (2026/11/04)
    public TicketBuyResult buyTwoDayPassport(Integer handedMoney) {
        checkAvailability(handedMoney, ONE_DAY_PRICE);
        quantity--;

        // TODO done nakamura メソッド内クラスを使っているが、これだと外部で使えない by jflute (2026/11/04)
        // スコープがローカル変数と同じ。なんというかローカルクラスと言っても良いかも。
        // $Javaって上から実行されるんだっけ？
        // クラスの構造(それぞれの宣言)自体は、上から実行とか関係なく定義の存在だけ見られるけど...
        // メソッドの中には「上から実行」、そこは普通の手続き型プログラムになる。
        // なので、メソッド内クラスの宣言も、宣言前は使えないし、宣言後なら使える。
        // ただ、今の状況で言うと、順番だけの話でもない。スコープの話。
        // メソッド内クラスなので、メソッドが終わったらその定義ごと破棄される。
        // なので戻り値で宣言して、呼び出し側に使ってもらおうとかできない。
        // 呼び出し側に使ってもらうクラスは、スコープが呼び出し側にも通じるものじゃないと。

        Ticket twoDayPassport = new Ticket(TWO_DAY_PRICE);

        TicketBuyResult result = new TicketBuyResult(twoDayPassport, handedMoney-TWO_DAY_PRICE);
        addSalesProceeds(TWO_DAY_PRICE);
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

    // return ≒ throw ?
    private void checkAvailability(int handedMoney, int displayPrice) {
        if(getQuantity() < 0) {
            throw new TicketSoldOutException("Sold out");
        }
        if(handedMoney < displayPrice) {
            throw new TicketShortMoneyException("Short money: " + handedMoney);
        }
    }

    private void addSalesProceeds(int displayPrice) {
        if(salesProceeds != null) {
            salesProceeds += displayPrice;
        }
        else {
            salesProceeds = displayPrice;
        }
    }

}
