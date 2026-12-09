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

// #1on1: $最近なんですけど、複数タスクを同時並行するようになった... (2026/11/20)
// $待ち時間もあるので。でもボールを渡すタイミングが一緒になったり、キャパわからなくて取りすぎ取らなさすぎ。
//
// 一つ意識してるのは、タスクを細かくさらに細分化。
// Aの作業、Bの作業、A待ちになったらBやる、Bも待ちになったらはい帰る？わけにもいかない。
// Aの作業の中で細かくA1, A2, A3って作業が分割できるはず...
// すべてが回答待ちってわけじゃなく、回答と関係ないA3があるかもしれない。
// A1, A2, A3まで全部やって回答待ちにするともったいなくて、
// A1, A2だけやって回答待ちにして、待ってる間はA3をやる。
// (探せば、どのみちやんなきゃいけないことってのがあるはず: 待ち要素に依存しない作業)
//
// キャパわからなくて、も、上記のもう少し細かく作業分割の習慣がついていけば、
// そもそもAの作業のボリュームがわかりやすくなってくる。
// その繰り返しをして、作業の分割力、ボリューム見積もり力を何年も鍛えていく。
// ベテランも間違えるけど、ベテランは誤差の範囲が正確になってくる。
// $分解するぞ
/**
 * @author jflute
 */
public class Ticket {

    // ===================================================================================
    //                                                                           Attribute
    //                                                                           =========
    private final int displayPrice; // written on ticket, park guest can watch this
    private boolean alreadyIn; // true means this ticket is unavailable
    private int remainingTimes;

    // ===================================================================================
    //                                                                         Constructor
    //                                                                         ===========
    public Ticket(int displayPrice, boolean inNight) {
        this.displayPrice = displayPrice;

        // #1on1: $あわわわ → 自分でわかってるの素晴らしい (2026/12/09)
        if (displayPrice == 7400 && inNight)
            this.remainingTimes = 2;
        else if (displayPrice == 7400)
            this.remainingTimes = 1;
        else if (displayPrice == 13200)
            this.remainingTimes = 2;
        else if (displayPrice == 22400)
            this.remainingTimes = 4;
    }

    // ===================================================================================
    //                                                                             In Park
    //                                                                             =======
    public void doInPark() {
        if (remainingTimes <= 0) {
            throw new IllegalStateException("Already in park by this ticket: displayedPrice=" + displayPrice);
        }
        remainingTimes -= 1;

        // #1on1: 既存のalreadyInの解釈 (2026/12/09)
        // A. とにかく1回入ればtrue
        // B. 使い切ったらtrue
        // 今の実装は "A" の想定で作られている。
        // $(C. 現在園内にいるかどうか？)のイメージだった
        // $でもalreadyという単語からすると状態感が少ないか...
        //
        // 既存コードをよく読む。変数のコメントに...
        // "true means this ticket is unavailable"
        // とあるので、実は "B" の可能性が高い。
        // だったら既存も名前をalreadyInじゃなくてunavailableにしてくれれば...
        // でもよくあるのが、シンプルな仕様の時代は、二つの概念が一つで表現できちゃっていた。
        //  o 1回以上入ったかどうか？
        //  o 使い切ったかどうか？
        // OneDayオンリー時代は、どっちも同じだった。
        // だから、alreadyInみたいな名前をつけてunavailableを表現するみたいなこと、
        // (良いか悪いかは置いておいて)よくある。
        // (まあ良いのは最初から意識して概念をハッキリさせた名前をしておくのが良いけど)
        //
        // ただ、TwoDayが登場したことで、分離しないといけなくなった。
        // (システムが小さい時は、色々な概念が一つの事象に混ざり込んでることがよくある、要注意)
        // (分離を見逃すとまた大変)
        //
        // $既存コードのベストプラクティスは？
        // 概念を分離しておいて、せめて変数名でハッキリ。
        // (javatryは、コメントはunavailableなのに、変数名はalreadyInでブレてる)
        // (さらなるベストで言うと、業務用語から統一)
        // 一方で、変数まで分けて作って置くか？ってところで言うと、やり過ぎ感は出る。
        // それを維持するのが難しいかも。どうせ同じtrue/falseだしみたいになるので。
        // 外れることもあるし。結局、ギャンブルではある。
        // $スタートアップの時期とデカくなってからの時期...
        // 時期によって最適なものが違うので、そこもジレンマ。

        // TODO nakamura "B" で実装し直しましょう by jflute (2026/12/09)
        alreadyIn = true;
    }

    // #1on1: モノレポのお話 (2026/12/09)
    // 意図的なモノレポ、モノレポのメリデメ
    // // AI時代の開発を爆速にする「モノレポ」のメリットとその実装例
    // https://zenn.dev/my_vision/articles/d8f7258ebd9eb4
    //
    // 「印象だけで良い悪いを判断しちゃいけない」
    //
    // // 応援してる "A" にもデメリットはあるよ
    // https://jflute.hatenadiary.jp/entry/20181008/yourademerit
    //
    // $抽象化能力いいな、こういうのどうやったら身につくか？
    // ありがとう。普段から抽象化を意識してる。
    // 特に勉強し初めの頃、意識して街なかで抽象化。
    // オブジェクト指向を鍛えようというきっかけから。
    // (jfluteは)オブジェクト指向がきっかけで抽象化の思考プロセスを意識できたと言える。
    // (オブジェクト指向じゃないと学べないわけじゃないけど、自分としては学びやすかった)
    //
    // また、そういう部分を意図的に鍛えようと思った。
    // 技術だけじゃなく技能を高めようと思っていた。(思考力、判断力、応用力)
    // そこのトレーニングを積極的にやっていた。
    // 
    // $AIもあるので、学びを抽象化していく必要性
    //
    // 変化は昔からあったので、変わらず、
    // 一つの学びから抽象化して広げていくのが効率よい成長につながる。
    //
    // 「プログラミングでプログラムを学ぶだけじゃなく技能を学ぶ」
    // 「プログラミング」はゲームみたいなもの。シミュレーションみたいなもの。
    // 技能を(意識すれば)学びやすいはずで、そこで積み上げた技能は将来別の作業をしても活きる。
    // だからこそjavatryで深堀りをしていっている。深堀り力を鍛えている。
    // 深堀りの結果が大事とよりかは、深堀りできる力(分解力や掘り下げ力などなど)が大事。
    // その意識の導きを1on1でやる。
    //
    // jfluteの日記を書くこと自体も、その技能トレーニングの一つ。
    // 言語化して自分に定着させる。人のためじゃなく自分のため。
    //
    // 元々新人時代にやっていたのは、紙のノートに学んだ座右の銘的なメモを書いていた。
    // 学びを大げさなイベントにしないと自分の深層で保持することができない。
    //
    // 概念力を鍛えていきましょう！

    // ===================================================================================
    //                                                                            Accessor
    //                                                                            ========
    public int getDisplayPrice() {
        return displayPrice;
    }

    public boolean isAlreadyIn() {
        return alreadyIn;
    }
}
