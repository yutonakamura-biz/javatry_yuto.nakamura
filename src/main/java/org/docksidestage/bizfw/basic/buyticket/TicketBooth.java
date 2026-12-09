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

// done nakamura ここに定義すると、OneDayのbuyメソッドのJavaDocが付いてしまう by jflute (2026/11/04)
// 外にうつしてコンストラクタを作ったところで、久保さんがあらかじめ Ticket.java を作ってくださってたことに気づいた...
// 学び：publicクラスとファイル名は合わせないといけない（インナークラスだったからこのファイル内に Ticket を作っても怒られなかった）
//public class Ticket {
//    boolean used = false;
//
//    // TWO_DAY_PRICEと場合分けしたいけど、classに引数を渡す方法がわからない...
//    // done nakamura hint1: Step03, Step04 を見てみましょう by jflute (2026/11/04)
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

// TODO done nakamura javadocお願いします。authorの追加を by jflute (2026/11/20)
// e.g. こういう感じに (他のクラスも見直してみてください)
///**
// * @author jflute
// * @author nakamura
// */
/**
 * @author jflute
 * @author yuto.nakamura
 */
public class TicketBooth {

    // ===================================================================================
    //                                                                          Definition
    //                                                                          ==========
    private static final int MAX_QUANTITY = 10;
    private static final int ONE_DAY_PRICE = 7400; // when 2019/06/15
    private static final int TWO_DAY_PRICE = 13200;
    private static final int FOUR_DAY_PRICE = 22400;
    private static final int NIGHT_TWO_DAY_PRICE = 7400;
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
    // TODO nakamura javadoc, 戻り値が追加されたので、@returnを追加しましょう by jflute (2026/11/20)
    // e.g.
    // * @return 購入したチケット (NotNull)
    /**
     * Buy one-day passport, method for park guest.
     * @param handedMoney The money (amount) handed over from park guest. (NotNull, NotMinus)
     * @throws TicketSoldOutException When ticket in booth is sold out.
     * @throws TicketShortMoneyException When the specified money is short for purchase.
     * @return Ticket (NotNull)
     */
    public Ticket buyOneDayPassport(Integer handedMoney) {
        checkAvailability(handedMoney, ONE_DAY_PRICE);
        --quantity;
        // done nakamura 変数名、先頭小文字慣習なのでrename修正を by jflute (2026/11/04)
        // メソッド名、変数は先頭小文字。クラス名は先頭大文字。
        Ticket oneDayTicket = new Ticket(ONE_DAY_PRICE, false);
        addSalesProceeds(ONE_DAY_PRICE);
        // TODO done nakamura return (...) の習慣、まああまりやらないので削除でいいかなと by jflute (2026/11/20)
        // $Cの名残かな...
        // 一応、Cではそういう書き方のスタイルはあったようだ。
        return oneDayTicket;
    }

    // done nakamura 何このクラスエラー (cannot be resolved to a type) が出ている by jflute (2026/11/04)
    public TicketBuyResult buyTwoDayPassport(Integer handedMoney) {
        checkAvailability(handedMoney, TWO_DAY_PRICE);
        quantity--;

        // done nakamura メソッド内クラスを使っているが、これだと外部で使えない by jflute (2026/11/04)
        // スコープがローカル変数と同じ。なんというかローカルクラスと言っても良いかも。
        // $Javaって上から実行されるんだっけ？
        // クラスの構造(それぞれの宣言)自体は、上から実行とか関係なく定義の存在だけ見られるけど...
        // メソッドの中には「上から実行」、そこは普通の手続き型プログラムになる。
        // なので、メソッド内クラスの宣言も、宣言前は使えないし、宣言後なら使える。
        // ただ、今の状況で言うと、順番だけの話でもない。スコープの話。
        // メソッド内クラスなので、メソッドが終わったらその定義ごと破棄される。
        // なので戻り値で宣言して、呼び出し側に使ってもらおうとかできない。
        // 呼び出し側に使ってもらうクラスは、スコープが呼び出し側にも通じるものじゃないと。

        Ticket twoDayPassport = new Ticket(TWO_DAY_PRICE, false);

        TicketBuyResult result = new TicketBuyResult(twoDayPassport, handedMoney - TWO_DAY_PRICE);
        addSalesProceeds(TWO_DAY_PRICE);
        return result;
    }
    // お釣りを変数に入れてから return すべきか迷った
    // handedMoney から 値段を引いているから内容は自明だし、変数に入れた後すぐ return するから不要だと判断
    // TwoDayPassport はまた別で quantity を持つべきか？


    public TicketBuyResult buyFourDayPassport(Integer handedMoney) {
        checkAvailability(handedMoney, FOUR_DAY_PRICE);
        quantity--;

        Ticket fourDayPassport = new Ticket(FOUR_DAY_PRICE, false);
        TicketBuyResult result = new TicketBuyResult(fourDayPassport, handedMoney - FOUR_DAY_PRICE);
        addSalesProceeds(FOUR_DAY_PRICE);
        return result;
    }

    public TicketBuyResult buyNightOnlyTwoDayPassport(Integer handedMoney) {
        checkAvailability(handedMoney, NIGHT_TWO_DAY_PRICE);
        quantity--;

        Ticket nightOnlyTwoDayPassport = new Ticket(NIGHT_TWO_DAY_PRICE, true);
        TicketBuyResult result = new TicketBuyResult(nightOnlyTwoDayPassport, handedMoney - NIGHT_TWO_DAY_PRICE);
        addSalesProceeds(NIGHT_TWO_DAY_PRICE);
        return result;
    }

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

    // TODO done nakamura タグコメントでカテゴライズしているので、Buy Ticket 内に定義で by jflute (2026/11/20)
    // return ≒ throw ?
    // #1on1: $このメソッド内でエラーを定義してもエラーとして扱われるのにビックリ (2026/11/20)
    // throwは、その名の通り「投げる」なので、例外クラスのインスタンスをnewして上に投げる！ってイメージ。
    // そのメソッドが中断するという意味では、return ≒ throw は合っている。
    // ただ、throwは戻り値を使わないのでそこが違う。中断が呼び出し側に連鎖していく。
    // (呼び出し側も)中断することがデフォルトになってるのがthrow。
    // returnは中断がデフォルトになってない、呼び出し側に委ねている。
    // $実務で見たのはcatchでモーダル出す
    // 解決したからもうthrowする必要がなくなったということ。
    //
    // #1on1: 抽象度が合ったメソッド名でいいね。 (2026/11/20)
    // $購入可能かどうか？がAvailabilityで合ってるか？
    // $最初check()だけだったが、jfluteさんの顔が浮かんだ
    // checkBuyingAvailability() とかにすればより具体的にはなるかなと。
    // 一方で具体的過ぎてもよくない例としては...
    // checkQuantityAndHandedMoney() とかは中の実装にメソッド名が依存し過ぎてる。
    // 増えたときにまたメソッド名に追加するの？って話になる。
    // チェックするのはBuyingAvailability、その内訳は実装を参照。くらいがバランス良いかなと。
    // $実務で疎結合って大事って学んだ
    // checkは疎すぎる、checkQuantityAndHandedMoney()密結合すぎる。
    // ちょうどいい抽象度を狙うのが大事。
    //
    // TODO nakamura 一方で、もっと実装の意図が伝わる名前にしてもいいかも。checkの方。 by jflute (2026/11/20)
    // checkも悪くないんだけど特徴として...
    // check:
    // o throwしてるのかboolean戻すのか(別のことするのか)はっきりしない
    // o チェックしてどっちが正しいのか？はっきりしない (availableだったらOK？unavailableだったらOK？)
    //  i 文脈でわかるんだけど、言葉だけで正確には表さない
    // $あまりにも中立的立ち位置すぎる
    // 疎結合大事って話だったけど...挙動に関してはあまり疎結合すぎるとわかりにくい。
    // (業務の詳細は疎結合で良いけど、挙動はハッキリしていた方が読み手は嬉しいかも)
    // (もちろんケースバイケースで、挙動も曖昧にあえてさせるケースもあるけど、疎結合狙って)
    // 例えば、throwIfNotAvailability() とかだったら、めちゃ直接的。
    // これはこれでアリ。
    // 一方で、よく使われる言葉として、assert:
    // e.g. assertBuyingAvailable()
    // o assertは、ほぼほぼダメならthrowする印象 (実質、throwIf...と近い)
    // o assertは、正常なケースが目的語になる (実質、throwIfNot...と近い)
    //  i checkは、どっちかハッキリしないのでややこしい e.g. checkSoldOut()
    // だから、メソッド名で使う単語に気を使う。
    // (抽象度も変わるし、迷うかどうかも変わる)
    // $ホスピタリティですね
    // $作り手は実装に注力しちゃう、呼び出し側はメソッド名を先に見る
    // 呼び出し側の視点にならないと良いメソッド名は考えられない。
    // $SIerでのこのへんの匙加減は？
    // ビジネスの話も絡めて。
    private void checkAvailability(int handedMoney, int displayPrice) {
        if (getQuantity() < 0) {
            throw new TicketSoldOutException("Sold out");
        }
        if (handedMoney < displayPrice) {
            throw new TicketShortMoneyException("Short money: " + handedMoney);
        }
    }

    private void addSalesProceeds(int displayPrice) {
        if (salesProceeds != null) {
            salesProceeds += displayPrice;
        } else {
            salesProceeds = displayPrice;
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
